# Purchase Order Service
A purchase order is the order made to a supplier by a customer. The order from a buyer would be split and assigned to diffreent data warehouses.

## Use Cases for Purchase Order Service
### 1. Events :
When a new purchase order is raised, or an existing one is amended, an event should be sent with the details of the update.
### 2. Data persistence :
Details on purchase orders should be stored in Enterprise Services for later interrogation.
# purchase-order-service
Enterprise Service for Purchase Order

|  Webservice: Job |  Status |
|---|---|
| Unit and Acceptance Test  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/customer-preferences-webservice/jobs/unit-and-acceptance-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)|
| Integration Test  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/customer-preferences-webservice/jobs/Integration-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |
| Docker Push  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/customer-preferences-webservice/jobs/build-and-push-docker-image/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |
| Kubernetes Deploy  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/customer-preferences-webservice/jobs/deploy-to-kube-dev/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |


###### Pull Request Status
| app | status|
|---|---|
| Web Service | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/customer-preferences-webservice/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| Extractor | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/customer-preferences-extractor/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| Data Extract | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/customer-preferences-dataextract/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| Test PR |  [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/customer-preferences-webservice/jobs/test-pr-merge/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |


# purchase-orders
Service to hold the purchase orders.

## Setup
This service uses Java, Gradle, and MongoDB.

#### Git hooks
You need to install the git hooks found in git/hooks into your own machine.  Do this by copying the hooks into the .git/hooks folder.
```
# Navigate to the root folder of the project
cp -R git/hooks/ .git/hooks/
```
Git should then pick them up automatically.  If it is not, check they are executable.  The hooks provide two aims.  One is to automatically update the JIRA_ID.txt file with the issue number found in the commit message. It can then be used in the Concourse pipeline.
The aim of the pre-commit hook is to run checkstyle on the code. It uses our custom xml to perform the check and will fail the commit if there are any breaches. You will need to set some git config commands.
```
git config --add checkstyle.jar config/checkstyle/checkstyle-7.5.1-all.jar
git config --add checkstyle.checkfile config/checkstyle/checkstyle.xml
```
#### Checkstyle/Codestyle
The project specific checkstyle/code style config can be found in the config folder.  For help on how to apply this in your IDE use [this](https://confluence.devops.mnscorp.net/display/EE/Checkstyle+with+IDEA) page.

## Build & Deploy
Kick off the build for all submodules (from the root folder) as `./gradlew <module>:build`. Example: `./gradlew webservice:build`

#### Inject Nexus Password

Add the nexus password from [vault](https://vault.platform.mnscorp.net/ui/vault/secrets/projects/show/mainframeservices/nexusPassword) in gradle.properties.
```
nexusPassword=<secret from vault>
```

It can also be injected as a command-line argument to gradle.

## Run (web service)
To run the web service via the command line navigate to the root folder and type `./gradlew webservice:bootRun`. This script will use gradle if it is already on your machine, otherwise it will download it. The gradle task bootRun will compile, run unit tests, and start the server. You can then navigate to [http://localhost:8080](http://localhost:8080).

### Tests (web service)
To run the Unit Tests type `./gradlew webservice:test`. These are standalone tests. The controller tests check output against the expected schema.
<br>
To run the Acceptance Tests type `./gradlew webservice:acceptanceTest`. These tests start up a server, and use mocked classes.
<br>
To run the Integration Tests type `./gradlew webservice:integrationTest`. These tests are for the whole system. They require a locally running MongoDb instance. The setup adds data to the database, then tests through the API that everything is as expected.

### To Specify VM parameters in gradle

```
gradle integrationTest -Dspring.profiles.active=prod --debug

gradlew test integrationTest acceptanceTest -PprojVersion=1.0.0 -Dspring.profiles.active=prod dockerPushImage

```

### Endpoints
- This service uses Swagger for non-prod. Once the app is running navigate to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- See the API console for endpoints. [API-Console](http://customer-preferences-console.prod.services.mnscorp.net/)
- For git information on the current build visit [http://localhost:8080/info](http://localhost:8080/info)
- Concourse pipeline found [here](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/purchase-order-service-webservice).
<hr>

#### Further Information
For more information visit the [Confluence](https://confluence.devops.mnscorp.net/display/SER/Enterprise+Services+Development) page.
Any questions, email the team at *grp-mainframeservicesteam@mnscorp.onmicrosoft.com*

## PR check
