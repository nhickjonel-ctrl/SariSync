const http=require('node:http'),fs=require('node:fs')
http.createServer((req,res)=>{
const file={'/':'index.html','/index.html':'index.html','/sw.js':'sw.js'}[req.url]
if(!file)return res.writeHead(404).end()
res.setHeader('Content-Type',file.endsWith('.js')?'text/javascript':'text/html; charset=utf-8')
res.end(fs.readFileSync(__dirname+'/'+file))
}).listen(4173,'127.0.0.1')
