"""config 공통 유틸."""

from dotenv import load_dotenv


_ENV_LOADED = False


def load_environment_once() -> None:
	""".env를 한 번만 로드한다."""
	global _ENV_LOADED
	if _ENV_LOADED:
		return
	load_dotenv()
	_ENV_LOADED = True