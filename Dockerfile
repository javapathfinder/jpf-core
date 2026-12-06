FROM eclipse-temurin:11-jdk-jammy

RUN apt-get update && apt-get install -y \
    git \
    unzip \
    bash \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /home/jpf-core

COPY . .

RUN sed -i 's/\r$//' gradlew && \
    chmod +x gradlew

RUN git config --global --add safe.directory /home/jpf-core

CMD ["bash"]