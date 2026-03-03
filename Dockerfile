FROM gradle:8.10-jdk21

WORKDIR /app

COPY . .

RUN gradle dependencies --no-daemon

CMD ["gradle", "clean", "test", "--no-daemon"]