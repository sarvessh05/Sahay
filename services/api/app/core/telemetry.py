import time
from typing import Callable
from fastapi import Request, Response
from starlette.middleware.base import BaseHTTPMiddleware

class SimpleMetricsRegistry:
    def __init__(self):
        self.request_count = 0
        self.total_envelopes_ingested = 0
        self.reverse_acks_generated = 0
        self.sync_errors = 0
        self.request_latencies = []

    def record_envelope_ingest(self, count: int):
        self.total_envelopes_ingested += count

    def record_reverse_ack(self, count: int):
        self.reverse_acks_generated += count

    def record_sync_error(self):
        self.sync_errors += 1

    def record_latency(self, duration_ms: float):
        self.request_latencies.append(duration_ms)
        if len(self.request_latencies) > 1000:
            self.request_latencies.pop(0)

    def generate_prometheus_metrics(self) -> str:
        avg_latency = (
            sum(self.request_latencies) / len(self.request_latencies)
            if self.request_latencies
            else 0.0
        )
        lines = [
            "# HELP sahay_http_requests_total Total HTTP requests received",
            "# TYPE sahay_http_requests_total counter",
            f"sahay_http_requests_total {self.request_count}",
            "",
            "# HELP sahay_envelopes_ingested_total Total DTN envelopes ingested",
            "# TYPE sahay_envelopes_ingested_total counter",
            f"sahay_envelopes_ingested_total {self.total_envelopes_ingested}",
            "",
            "# HELP sahay_reverse_acks_total Total reverse delivery ACKs emitted",
            "# TYPE sahay_reverse_acks_total counter",
            f"sahay_reverse_acks_total {self.reverse_acks_generated}",
            "",
            "# HELP sahay_sync_errors_total Total failed sync requests",
            "# TYPE sahay_sync_errors_total counter",
            f"sahay_sync_errors_total {self.sync_errors}",
            "",
            "# HELP sahay_request_latency_ms_avg Average request latency in milliseconds",
            "# TYPE sahay_request_latency_ms_avg gauge",
            f"sahay_request_latency_ms_avg {avg_latency:.2f}",
        ]
        return "\n".join(lines) + "\n"

metrics_registry = SimpleMetricsRegistry()

class PrometheusMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request: Request, call_next: Callable) -> Response:
        metrics_registry.request_count += 1
        start_time = time.time()
        try:
            response = await call_next(request)
            return response
        except Exception:
            metrics_registry.record_sync_error()
            raise
        finally:
            duration_ms = (time.time() - start_time) * 1000
            metrics_registry.record_latency(duration_ms)
