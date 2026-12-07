FROM eclipse-temurin:17-jdk-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends swi-prolog-nox \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY src/ ./src/
COPY prolog/ ./prolog/
COPY run.sh test.sh ./

RUN chmod +x run.sh test.sh \
    && mkdir -p out \
    && find src/main/java -name "*.java" > sources.txt \
    && javac --release 17 -encoding UTF-8 -d out @sources.txt \
    && rm sources.txt

CMD ["java", "-cp", "out", "com.campusnav.Main"]
