"""PostgreSQL 설정"""

import os
from dataclasses import dataclass
from functools import cached_property

# TODO : PostgreSQL 담당자의 추가 설정 필요. (예: SSL, 커넥션 풀링 등)
@dataclass(frozen=True)
class PostgresConfig:
    HOST: str = os.getenv("POSTGRES_HOST", "localhost")
    PORT: int = int(os.getenv("POSTGRES_PORT", "5432"))
    DB: str = os.getenv("POSTGRES_DB", "birdstrike")
    USER: str = os.getenv("POSTGRES_USER", "postgres")
    PASSWORD: str = os.getenv("POSTGRES_PASSWORD", "")

    def __post_init__(self):
        if not self.PASSWORD:
            raise ValueError("POSTGRES_PASSWORD 환경변수가 필요합니다.")

    @cached_property
    def jdbc_url(self) -> str:
        return f"jdbc:postgresql://{self.HOST}:{self.PORT}/{self.DB}"

    @cached_property
    def jdbc_properties(self) -> dict[str, str]:
        return {
            "user": self.USER,
            "password": self.PASSWORD,
            "driver": "org.postgresql.Driver",
            "ssl": "false",
        }


postgres_config = PostgresConfig()