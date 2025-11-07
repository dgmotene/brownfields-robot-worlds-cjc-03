MVN = mvn
VERSION = $(shell $(MVN) help:evaluate -Dexpression=project.version -q -DforceStdout)
RELEASE_VERSION = $(shell echo $(VERSION) | sed 's/-SNAPSHOT//')
BUILD_TYPE ?= dev

.PHONY: all clean compile test run run-reference-server run-robot-world-server package release tag-release

all:
	clean compile test

clean:
	$(MVN) clean

compile:
	$(MVN)	compile

test:
	$(MVN)	test

run-1x1-ref-unitTests:
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.ClientConnectionTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.FireCommandTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.ReloadCommandTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.RepairCommandTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.RobotMakerTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.RobotMovementTests'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.RobotTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.TurnLeftCommandTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.client.TurnRightCommandTest'

    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.protocol.CommandProcessorTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.protocol.LookResponseTest'

    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.DumpCommandTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.LakeObstacleTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.MountainObstacleTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.PitObstacleTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.PositionFinderTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.RobotWorldServerConfigTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.ShieldSystemTests'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.VisionFinderTest'
    $(MVN) test '-Dtest=za.co.wethinkcode.unitTests.server.WorldTest'


run: run-reference-server run-robot-world-server

run-reference-server: clean package
	$(MVN) test '-Dtest=za.co.wethinkcode.acceptanceTests.*Tests' '-Dserver.jar=libs/reference-server-0.2.3.jar'

run-robot-world-server:clean package
	$(MVN) test '-Dtest=za.co.wethinkcode.acceptanceTests.*Tests' '-Dserver.jar=target/robot-world-0.0.2-jar-with-dependencies.jar'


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
	$(MAKE) run-reference-server
	@echo "Running tests against RobotWorldServer"
	$(MAKE) run-robot-world-server
	@echo "Tagging release $(RELEASE_VERSION)"
	git tag -a "release-$(RELEASE_VERSION)" -m "Release version $(RELEASE_VERSION)"
	git push origin "release-$(RELEASE_VERSION)"