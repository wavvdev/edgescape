JAVA_HOME_19 := $(CURDIR)/.jdk/jdk-19.0.2+7/Contents/Home
JAVA_HOME_21 := /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home

.PHONY: server client clean

server:
	docker compose up -d
	cd server && JAVA_HOME=$(JAVA_HOME_19) ./gradlew run

client:
	cd client && JAVA_HOME=$(JAVA_HOME_21) ./gradlew build -q && \
	$(JAVA_HOME_21)/bin/java -jar build/libs/darkan-client-shaded.jar 127.0.0.1

clean:
	docker compose down
	cd server && ./gradlew clean
	cd client && ./gradlew clean
