// k6 run -e BASE=https://your-app.onrender.com load-tests/browse.js      (CNF08-CNF10: 200 users at once)
// Read-only traffic: it does not test login, seat holding or payment.
import http from "k6/http";
import { check, sleep } from "k6";

const BASE = __ENV.BASE || "http://localhost:8088/elide";

export const options = {
    stages: [
        { duration: "1m", target: 200 },
        { duration: "3m", target: 200 },
        { duration: "30s", target: 0 },
    ],
    thresholds: {
        http_req_failed: ["rate<0.01"],
        http_req_duration: ["p(95)<2000"],
    },
};

export default function () {
    const programme = http.get(`${BASE}/rest/data/showtimes?page=0`);
    check(programme, { "programme 200": (r) => r.status === 200 });
    const first = programme.status === 200 ? programme.json("items.0.eventId") : null;
    if (first) check(http.get(`${BASE}/rest/data/events/${first}/seatmap`), { "seat map 200": (r) => r.status === 200 });
    sleep(Math.random() * 3 + 1);
}
