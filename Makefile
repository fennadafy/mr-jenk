# This declares all those targets as command targets, even if files with the same names exist.
.PHONY: start-all stop restart rebuild start-front

start-all:
	docker compose up --build

stop:
	docker compose down

restart:
	docker compose down
	docker compose up --build

rebuild:
	docker compose build --no-cache

# start-front:
# 	cd frontend && ng serve

setup-front:
	bash scripts/setup-front.sh

start-front:
	cd frontend && npm exec -- ng serve
