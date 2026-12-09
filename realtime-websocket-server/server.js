const { WebSocketServer, WebSocket } = require('ws');
const readline = require('node:readline');
const host = '127.0.0.1';
const port = 8081;
const server = new WebSocketServer({ host, port, maxPayload: 4096 });
function send(client, payload) {
  if (client.readyState === WebSocket.OPEN) client.send(JSON.stringify(payload));
}
function broadcastUpdate() {
  for (const client of server.clients) send(client, { type: 'ANTREAN_UPDATED' });
}
server.on('listening', () => console.log(`SANTIK WebSocket aktif: ws://${host}:${port}`));
server.on('connection', client => {
  client.on('error', error => console.error(error.message));
  send(client, { type: 'CONNECTED', message: 'Terhubung ke server SANTIK' });
  client.on('message', (data, binary) => {
    const message = binary ? '' : data.toString().toUpperCase();
    if (message === 'PING') send(client, { type: 'PONG' });
    else if (message === 'ANTREAN_CHANGED') broadcastUpdate();
    else send(client, { type: 'ERROR', message: 'Pesan tidak didukung' });
  });
});
server.on('error', error => { console.error(error.message); process.exitCode = 1; });
const terminal = readline.createInterface({ input: process.stdin });
function stop() {
  terminal.close();
  for (const client of server.clients) client.terminate();
  server.close();
}
terminal.on('line', line => {
  if (line.trim().toLowerCase() === 'test') broadcastUpdate();
  if (line.trim().toLowerCase() === 'stop') stop();
});
process.on('SIGINT', stop);
