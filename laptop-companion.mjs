import http from "node:http";

const PORT = 8765;

// Update these values or hook them to your Gemini/Antigravity logs
let stats = {
  quotaPercent: 68,
  requestsToday: 148,
  tokensDisplay: "42.5K"
};

const server = http.createServer((req, res) => {
  if (req.url === "/stats" && req.method === "GET") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify(stats));
    return;
  }
  res.writeHead(404);
  res.end("Not found");
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`AMIT DeskHub Laptop Companion listening on http://0.0.0.0:${PORT}/stats`);
});
