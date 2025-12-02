MVN      = mvn
VERSION  = $(shell $(MVN) help:evaluate -Dexpression=project.version -q -DforceStdout)
JAR      = target/robot-worlds-jar-with-dependencies.jar
IMAGE    = gitlab.wethinkco.de:5050/cantemacjc025/brownfields-robot-worlds-cjc-03
TAG      = latest
space  := $(empty) $(empty)
comma  := ,

# -----------------------------------------------------------------
.PHONY: all clean compile test package image push run-*

all: clean compile run-unitTests image

# Clean build artifacts and docker images
clean: clean-containers
	$(MVN) clean
	-docker rmi $(IMAGE):$(TAG) 2>/dev/null || true

# Compile the source code
compile:
	$(MVN) compile

# Run unit tests
run-unitTests:
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.client.*Test
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.server.*Test
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.protocol.*Test

# package the application
package:
	$(MVN) package -DskipTests

# package then build docker image
image: package
	docker buildx build --provenance=false -t $(IMAGE):$(TAG) .
# push the docker image to registry
push:
	docker push $(IMAGE):$(TAG)
# pull the docker image from registry
pull:
	docker pull $(IMAGE):$(TAG)
# Run acceptance tests against reference server
run-all-ref: run-obstacle-1x1 run-no-obstacle-2x2 run-obstacle-2x2 run-obstacle-01-2x2

# Run server with 1x1 no obstacle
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
# Run server with 2x2 no obstacle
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
# Run server with 2x2 obstacle at (1,1)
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
# Run server with 2x2 obstacle at (0,1)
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
# Run acceptance tests against our Robot World Server using Docker
run: run-1x1 run-2x2-no run-2x2-obstacle-11 run-2x2-obstacle-01 run-save-and-restore run-restore-persisted
# ------------------- Run server with world config ---------------
# 1x1 obstacle world
run-1x1:
	docker run --name rw-1x1 -p 5050:5050 $(IMAGE):$(TAG) -s 1
	@sleep 2
	$(MAKE) _run-tests TESTS="MoveForwardTests LaunchRobotTests RobotLookTests RobotStateTests"
	-docker stop rw-1x1 && docker rm rw-1x1

# 2x2 no obstacle
run-2x2-no:
	docker run --name rw-2x2-no -p 5050:5050 $(IMAGE):$(TAG) -s 2
	@sleep 2
	$(MAKE) _run-tests TESTS="LaunchRobot2x2WorldTests"
	-docker stop rw-2x2-no && docker rm rw-2x2-no

# 2x2 obstacle at (1,1)
run-2x2-obstacle-11:
	docker run --name rw-2x2-11 -p 5050:5050 $(IMAGE):$(TAG) -s 2 -o 1,1
	@sleep 2
	$(MAKE) _run-tests TESTS="LaunchRobot2x2WithObstacleTests"
	-docker stop rw-2x2-11 && docker rm rw-2x2-11

# 2x2 obstacle at (0,1)
run-2x2-obstacle-01:
	docker run --name rw-2x2-01 -p 5050:5050 $(IMAGE):$(TAG) -s 2 -o 0,1
	@sleep 2
	$(MAKE) _run-tests TESTS="RobotLook2x2WorldTests"
	-docker stop rw-2x2-01 && docker rm rw-2x2-01

# Run SaveAndRestoreCustomWorldTests in Docker
run-save-and-restore:
	docker run -d --name rw-save-restore -p 5050:5050 $(IMAGE):$(TAG) -s 2
	@sleep 2
	$(MAKE) _run-tests TESTS="SaveAndRestoreCustomWorldTests"
	-docker stop rw-save-restore && docker rm rw-save-restore

# Run RestorePersistedWorldTests in Docker
run-restore-persisted:
	docker run -d --name rw-restore-persisted -p 5050:5050 $(IMAGE):$(TAG) -s 2
	@sleep 2
	$(MAKE) _run-tests TESTS="RestorePersistedWorldTests"
	-docker stop rw-restore-persisted && docker rm rw-restore-persisted


# Run acceptance tests against our Robot World Server using local scripts
run-all-robot-world: run-robot-world-obstacle-1x1 run-robot-world-no-obstacle-2x2 run-robot-world-obstacle-2x2 run-robot-world-obstacle-01-2x2 run-save-and-restore-local run-save-and-restore-docker run-restore-persisted-local run-restore-persisted-docker

# Run robot world server with 1x1 no obstacle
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

# Run server with 2x2 no obstacle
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

# Run server with 2x2 obstacle at (1,1)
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

# Run server with 2x2 obstacle at (0,1)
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

# Run SaveAndRestoreCustomWorldTests using local Robot World server script
run-save-and-restore-local:
	chmod +x run-robot-world-server-no-obstacle-2x2.sh
	./run-robot-world-server-no-obstacle-2x2.sh
	sleep 3
	@if [ -f /tmp/robot-world-server-no-obstacle-2x2.pid ]; then \
		SERVER_PID=$$(cat /tmp/robot-world-server-no-obstacle-2x2.pid); \
		$(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.SaveAndRestoreCustomWorldTests; \
		kill $$SERVER_PID; \
		rm -f /tmp/robot-world-server-no-obstacle-2x2.pid; \
		echo "Robot World Server (2x2 no obstacle) stopped after SaveAndRestoreCustomWorldTests"; \
	else \
		echo "Error: PID file not found"; \
		exit 1; \
	fi

# Run RestorePersistedWorldTests using local Robot World server script
run-restore-persisted-local:
	chmod +x run-robot-world-server-no-obstacle-2x2.sh
	./run-robot-world-server-no-obstacle-2x2.sh
	sleep 3
	@if [ -f /tmp/robot-world-server-no-obstacle-2x2.pid ]; then \
		SERVER_PID=$$(cat /tmp/robot-world-server-no-obstacle-2x2.pid); \
		$(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.RestorePersistedWorldTests; \
		kill $$SERVER_PID; \
		rm -f /tmp/robot-world-server-no-obstacle-2x2.pid; \
		echo "Robot World Server (2x2 no obstacle) stopped after RestorePersistedWorldTests"; \
	else \
		echo "Error: PID file not found"; \
		exit 1; \
	fi

# Run acceptance tests against our Robot World Server using Docker
run: run-1x1 run-2x2-no run-2x2-obstacle-11 run-2x2-obstacle-01 run-save-and-restore-docker run-restore-persisted-docker
# ------------------- Run server with world config ---------------
# 1x1 obstacle world
run-1x1:
	docker run -d --name rw-1x1 -p 5050:5050 $(IMAGE):$(TAG) -s 1
	@sleep 2
	$(MAKE) _run-tests TESTS="MoveForwardTests LaunchRobotTests RobotLookTests RobotStateTests"
	-docker stop rw-1x1 && docker rm rw-1x1

# 2x2 no obstacle
run-2x2-no:
	docker run -d --name rw-2x2-no -p 5050:5050 $(IMAGE):$(TAG) -s 2
	@sleep 2
	$(MAKE) _run-tests TESTS="LaunchRobot2x2WorldTests"
	-docker stop rw-2x2-no && docker rm rw-2x2-no

# 2x2 obstacle at (1,1)
run-2x2-obstacle-11:
	docker run -d --name rw-2x2-11 -p 5050:5050 $(IMAGE):$(TAG) -s 2 -o 1,1
	@sleep 2
	$(MAKE) _run-tests TESTS="LaunchRobot2x2WithObstacleTests"
	-docker stop rw-2x2-11 && docker rm rw-2x2-11

# 2x2 obstacle at (0,1)
run-2x2-obstacle-01:
	docker run -d --name rw-2x2-01 -p 5050:5050 $(IMAGE):$(TAG) -s 2 -o 0,1
	@sleep 2
	$(MAKE) _run-tests TESTS="RobotLook2x2WorldTests"
	-docker stop rw-2x2-01 && docker rm rw-2x2-01

# Run SaveAndRestoreCustomWorldTests against Docker server
run-save-and-restore-docker:
	docker run -d --name rw-save-restore -p 5050:5050 $(IMAGE):$(TAG) -s 2
	@sleep 2
	$(MAKE) _run-tests TESTS="SaveAndRestoreCustomWorldTests"
	-docker stop rw-save-restore && docker rm rw-save-restore

# Run RestorePersistedWorldTests against Docker server
run-restore-persisted-docker:
	docker run -d --name rw-restore-persisted -p 5050:5050 $(IMAGE):$(TAG) -s 2
	@sleep 2
	$(MAKE) _run-tests TESTS="RestorePersistedWorldTests"
	-docker stop rw-restore-persisted && docker rm rw-restore-persisted


# Helper: run Maven acceptance tests
_run-tests:
	@echo "Running tests: $(TESTS)"
	$(eval TEST_ARGS := $(subst $(space),$(comma),$(strip $(TESTS))))
	$(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.$(TEST_ARGS)
# clean up all docker containers
clean-containers:
	@echo "Removing all Robot World containers..."
	-docker rm -f rw-1x1 rw-2x2-no rw-2x2-11 rw-2x2-01 2>/dev/null || true

# Build release version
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
# tag the release in git
tag-release: release
	@echo "Running tests against reference server"
	$(MAKE) run
	@echo "Running tests against RobotWorldServer"
	$(MAKE) run-robot-world
	@echo "Tagging release $(RELEASE_VERSION)"
	git tag -a "release-$(RELEASE_VERSION)" -m "Release version $(RELEASE_VERSION)"
	git push origin "release-$(RELEASE_VERSION)"

# helper: run the Maven acceptance tests against localhost:PORT
define _run-tests
	$(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.$(1)

endef