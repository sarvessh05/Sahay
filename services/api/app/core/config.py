import os
from pydantic_settings import BaseSettings, SettingsConfigDict

class Settings(BaseSettings):
    PROJECT_NAME: str = "Sahay DTN Coordination Gateway"
    API_V1_STR: str = "/v1"
    
    # Database & Supabase Settings
    DATABASE_URL: str = "postgresql+asyncpg://postgres:postgres@127.0.0.1:54322/postgres"
    SUPABASE_URL: str = "http://127.0.0.1:54321"
    SUPABASE_ANON_KEY: str = "eyJhYnN0cmFjdCI6ImFub24ifQ=="
    SUPABASE_SERVICE_ROLE_KEY: str = "eyJhYnN0cmFjdCI6InNlcnZpY2Vfcm9sZSJ9"
    
    # Server Gateway Key Pair for Signing Reverse ACKs
    GATEWAY_DEVICE_ID: str = "GATEWAY-SERVER-01"
    GATEWAY_PRIVATE_KEY_BASE64: str = "dGVzdF9wcml2YXRlX2tleV9iYXNlNjQ="

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore"
    )

settings = Settings()
