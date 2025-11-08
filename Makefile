MVN = mvn
VERSION = $(shell $(MVN) help:evaluate -Dexpression=project.version -q -DforceStdout)
RELEASE_VERSION = $(shell echo $(VERSION) | sed 's/-SNAPSHOT//')
BUILD_TYPE ?= dev

.PHONY: all clean compile test run run-reference-server run-robot-world run-robot-world-obstacle-1x1 run-robot-world-no-obstacle-2x2 run-robot-world-obstacle-2x2 run-robot-world-obstacle-01-2x2 package release tag-release

all:
	clean compile test

clean:
	$(MVN) clean

compile:
	$(MVN)	compile

test:
	$(MVN)	test

run-unitTests:
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.client.*Test
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.server.*Test
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.protocol.*Test


run: run-obstacle-1x1 run-no-obstacle-2x2 run-obstacle-2x2 run-obstacle-01-2x2

run-obstacle-1x1:
	chmod +x run-reference-server-1x1.sh
	./run-reference-server-1x1.sh
	sleep 3
	@if [ -f /tmp/reference-server-1x1.pid ]; then \
        SERVER_PID=$$(cat /tmp/reference-server-1x1.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.MoveForwardTests; \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.LaunchRobotTests; \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RobotLookTests; \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RobotStateTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/reference-server-1x1.pid; \
        echo "Reference Server (1x1 obstacle) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-no-obstacle-2x2:
	chmod +x run-reference-server-no-obstacle-2x2.sh
	./run-reference-server-no-obstacle-2x2.sh
	sleep 3
	@if [ -f /tmp/reference-server-no-obstacle-2x2.pid ]; then \
        SERVER_PID=$$(cat /tmp/reference-server-no-obstacle-2x2.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.LaunchRobot2x2WorldTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/reference-server-no-obstacle-2x2.pid; \
        echo "reference Server (2x2 no obstacle) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-obstacle-2x2:
	chmod +x run-reference-server-obstacle-11-2x2.sh
	./run-reference-server-obstacle-11-2x2.sh
	sleep 3
	@if [ -f /tmp/reference-server-obstacle-11-2x2.pid ]; then \
        SERVER_PID=$$(cat /tmp/reference-server-obstacle-11-2x2.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.LaunchRobot2x2WithObstacleTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/reference-server-obstacle-11-2x2.pid; \
        echo "Reference Server (2x2 with obstacle) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-obstacle-01-2x2:
	chmod +x run-reference-server-obstacle-01-2x2.sh
	./run-reference-server-obstacle-01-2x2.sh
	sleep 3
	@if [ -f /tmp/reference-server-obstacle-01-2x2.pid ]; then \
        SERVER_PID=$$(cat /tmp/reference-server-obstacle-01-2x2.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RobotLook2x2WorldTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/reference-server-obstacle-01-2x2.pid; \
        echo "Reference Server (0,1 obstacle in 2x2) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-robot-world: run-robot-world-obstacle-1x1 run-robot-world-no-obstacle-2x2 run-robot-world-obstacle-2x2 run-robot-world-obstacle-01-2x2

run-robot-world-obstacle-1x1:
	chmod +x run-robot-world-server-1x1.sh
	./run-robot-world-server-1x1.sh
	sleep 3
	@if [ -f /tmp/robot-world-server-1x1.pid ]; then \
        SERVER_PID=$$(cat /tmp/robot-world-server-1x1.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.MoveForwardTests; \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.LaunchRobotTests; \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RobotLookTests; \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RobotStateTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/robot-world-server-1x1.pid; \
        echo "Robot World Server (1x1 obstacle) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-robot-world-no-obstacle-2x2:
	chmod +x run-robot-world-server-no-obstacle-2x2.sh
	./run-robot-world-server-no-obstacle-2x2.sh
	sleep 3
	@if [ -f /tmp/robot-world-server-no-obstacle-2x2.pid ]; then \
        SERVER_PID=$$(cat /tmp/robot-world-server-no-obstacle-2x2.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.LaunchRobot2x2WorldTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/robot-world-server-no-obstacle-2x2.pid; \
        echo "Robot World Server (2x2 no obstacle) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-robot-world-obstacle-2x2:
	chmod +x run-robot-world-server-obstacle-11-2x2.sh
	./run-robot-world-server-obstacle-11-2x2.sh
	sleep 3
	@if [ -f /tmp/robot-world-server-obstacle-11-2x2.pid ]; then \
        SERVER_PID=$$(cat /tmp/robot-world-server-obstacle-11-2x2.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.LaunchRobot2x2WithObstacleTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/robot-world-server-obstacle-11-2x2.pid; \
        echo "Robot World Server (2x2 with obstacle) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

run-robot-world-obstacle-01-2x2:
	chmod +x run-robot-world-server-obstacle-01-2x2.sh
	./run-robot-world-server-obstacle-01-2x2.sh
	sleep 3
	@if [ -f /tmp/robot-world-server-obstacle-01-2x2.pid ]; then \
        SERVER_PID=$$(cat /tmp/robot-world-server-obstacle-01-2x2.pid); \
        $(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RobotLook2x2WorldTests; \
        kill $$SERVER_PID; \
        rm -f /tmp/robot-world-server-obstacle-01-2x2.pid; \
        echo "Robot World Server (0,1 obstacle in 2x2) stopped"; \
    else \
        echo "Error: PID file not found"; \
        exit 1; \
    fi

package:
	$(MVN) package -DskipTests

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
	$(MAKE) run
	@echo "Running tests against RobotWorldServer"
	$(MAKE) run-robot-world
	@echo "Tagging release $(RELEASE_VERSION)"
	git tag -a "release-$(RELEASE_VERSION)" -m "Release version $(RELEASE_VERSION)"
	git push origin "release-$(RELEASE_VERSION)"