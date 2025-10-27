MVN = mvn
MAIN = za.co.wethinkcode.server.RobotWorldServer
TARGET = target/*.jar
REFERENCE_SERVER_JAR = libs/reference-server-0.2.3.jar
VERSION = $(shell $(MVN) help:evaluate -Dexpression=project.version -q -DforceStdout)
RELEASE_VERSION = $(shell echo $(VERSION) | sed 's/-SNAPSHOT//')
BUILD_TYPE ?= dev

.PHONY: all clean compile test run run-reference-server run-robot-world-server package release tag-release

all:
	clean compile test

clean:
	$(MVN) clean
	@rm -f /tmp/reference-server.pid /tmp/robot-world-server.pid

compile:
	$(MVN)	compile

test:
	$(MVN)	test

run: run-reference-server run-robot-world-server

run-reference-server:
	@echo "Running reference server"
	chmod +x ./run-reference-server.sh
	./run-reference-server.sh
	@if [ -f /tmp/reference-server.pid ]; then \
        SERVER_PID=$$(cat /tmp/reference-server.pid); \
        $(MVN) test || { kill $$SERVER_PID; rm -f /tmp/reference-server.pid; exit 1; }; \
        kill $$SERVER_PID; \
        rm -f /tmp/reference-server.pid; \
        echo "Reference server stopped"; \
    else \
        echo "Error: Reference server PID file not found"; \
        exit 1; \
    fi

run-robot-world-server:
	@echo "Running RobotWorldServer"
	$(MVN) clean
	$(MVN) compile
	$(MVN) package -DskipTests
	chmod +x run-robot-world-server.sh
	./run-robot-world-server.sh
	@if [ -f /tmp/robot-world-server.pid ]; then \
        SERVER_PID=$$(cat /tmp/robot-world-server.pid); \
        $(MVN) test || { kill $$SERVER_PID; \ rm -f /tmp/robot-world-server.pid; exit 1; }; \
        kill $$SERVER_PID; \
        rm -f /tmp/robot-world-server.pid; \
        echo "RobotWorldServer stopped"; \
    else \
        echo "Error: RobotWorldServer PID file not found"; \
        exit 1; \
    fi

package:
	$(MVN) package

release: clean
	@if [ "$(BUILD_TYPE)" = "release" ]; then \
        echo "Preparing release version $(RELEASE_VERSION)"; \
        sed -i 's/<version>$(VERSION)</version>/<version>$(RELEASE_VERSION)</version>/' pom.xml; \
        $(MVN) package -DskipTests; \
        echo "Restoring pom.xml to SNAPSHOT version"; \
        sed -i 's/<version>$(RELEASE_VERSION)</version>/<version>$(VERSION)</version>/' pom.xml; \
    else \
        echo "Building development version $(VERSION)"; \
        $(MVN) package -DskipTests; \
    fi

tag-release: release
	@echo "Running tests against reference server"
	$(MAKE) run-reference-server
	@echo "Running tests against RobotWorldServer"
	$(MAKE) run-robot-world-server
	@echo "Tagging release $(RELEASE_VERSION)"
	git tag -a "release-$(RELEASE_VERSION)" -m "Release version $(RELEASE_VERSION)"
	git push origin "release-$(RELEASE_VERSION)"