FROM python:3.11-slim

WORKDIR /app

# Install build and system dependencies
RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    curl \
    libpq-dev \
    && rm -rf /var/lib/apt/lists/*

# Install python dependencies
COPY pyproject.toml .
RUN pip install --no-cache-dir \
    fastapi>=0.115.0 \
    uvicorn[standard]>=0.30.0 \
    pydantic>=2.8.0 \
    pydantic-settings>=2.4.0 \
    cryptography>=43.0.0 \
    PyJWT>=2.9.0 \
    supabase>=2.7.0 \
    asyncpg>=0.29.0 \
    sqlalchemy>=2.0.30 \
    pytest>=8.3.0

# Copy application source code
COPY . .

EXPOSE 8000

CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
