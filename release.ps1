$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if (!(Test-Path "$env:JAVA_HOME\bin\keytool.exe")) { $env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr' }
if (!$env:ANDROID_HOME) { $env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk" }
$folder="$env:LOCALAPPDATA\SariSyncSigning"
New-Item -ItemType Directory -Force $folder | Out-Null
$env:SARI_KEY="$folder\release.p12"
try {
    if (!(Test-Path "$folder\password.xml")) {
        if (Test-Path $env:SARI_KEY) { throw 'Recover the original signing password first.' }
        $random=New-Object byte[] 32
        [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($random)
        ConvertTo-SecureString ([Convert]::ToBase64String($random)) -AsPlainText -Force | Export-Clixml "$folder\password.xml"
    }
    $env:SARI_PASS=[Net.NetworkCredential]::new('',(Import-Clixml "$folder\password.xml")).Password
    if (!(Test-Path $env:SARI_KEY)) {
        & "$env:JAVA_HOME\bin\keytool.exe" -genkeypair -alias sarisync -keyalg RSA -keysize 3072 -validity 11000 -dname 'CN=SariSync' -keystore $env:SARI_KEY -storetype PKCS12 -storepass:env SARI_PASS
        if ($LASTEXITCODE) { throw 'Key generation failed' }
    }
    & .\gradlew.bat assembleRelease bundleRelease @args
    if ($LASTEXITCODE) { throw 'Release build failed' }
    Copy-Item (Get-ChildItem build/outputs/apk/release/*.apk)[0].FullName SariSync.apk
    Copy-Item (Get-ChildItem build/outputs/bundle/release/*.aab)[0].FullName SariSync.aab
} finally {
    Remove-Item Env:SARI_PASS,Env:SARI_KEY -ErrorAction SilentlyContinue
}
