MVN      = mvn
VERSION  = $(shell $(MVN) help:evaluate -Dexpression=project.version -q -DforceStdout)
JAR      = target/robot-worlds-jar-with-dependencies.jar
IMAGE    = gitlab.wethinkco.de:5050/cantemacjc025/brownfields-robot-worlds-cjc-03
TAG      = latest
# Top of Makefile
space  := $(empty) $(empty)
comma  := ,

# -----------------------------------------------------------------
.PHONY: all clean compile test package image push run-*

all: clean compile run-unitTests image

clean:
	$(MVN) clean
	-docker rmi $(IMAGE):$(TAG) 2>/dev/null || true

compile:
	$(MVN) compile

run-unitTests:
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.client.*Test
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.server.*Test
	$(MVN) test -Dtest=za.co.wethinkcode.unitTests.protocol.*Test


package:
	$(MVN) package -DskipTests

# ------------------- Docker ---------------------------------------
image: package
	docker build -t $(IMAGE):$(TAG) .

push: image
	docker push $(IMAGE):$(TAG)

run-all-ref: run-obstacle-1x1 run-no-obstacle-2x2 run-obstacle-2x2 run-obstacle-01-2x2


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

run: run-1x1 run-2x2-no run-2x2-obstacle-11 run-2x2-obstacle-01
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

# Helper: run Maven acceptance tests
_run-tests:
	@echo "Running tests: $(TESTS)"
	$(eval TEST_ARGS := $(subst $(space),$(comma),$(strip $(TESTS))))
	$(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.$(TEST_ARGS)

clean-containers:
	@echo "Removing all Robot World containers..."
	-docker rm -f rw-1x1 rw-2x2-no rw-2x2-11 rw-2x2-01 2>/dev/null || true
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
# -----------------------------------------------------------------
# Helper: run the Maven acceptance tests against localhost:PORT
# The port is the one we mapped (-p XXXX:5050)
define _run-tests
	$(MVN) test -Dtest=za.co.wethinkcode.acceptanceTests.$(1)

endef