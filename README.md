# jaycee.ai

Original project name: Jaycee_01

Jaycee is an experimental AI application developed in 2023. It processes text one character at a time and uses patterns stored in Elasticsearch to predict what comes next. The browser interface lets you inspect those patterns and feed a prediction back into the application.

**Historical portfolio archive.** Cédric Jaubert developed Jaycee before adopting Git. The preserved source files have modification dates from April to October 2023. These dates give an approximate development period. The original implementation and [French launch notes](doc_readme_how_to_run.txt) are preserved, and no active development is planned.

## Project size

The project contains **304 files**. Of these, **276 files** account for **20,637 lines of source code and JSON data**, including comments and blank lines.

| Content | Files | Lines |
| --- | ---: | ---: |
| Java, including embedded Painless scripts | 89 | 12,969 |
| Browser interface (HTML, CSS and JavaScript) | 16 | 1,082 |
| Elasticsearch mappings and query templates | 20 | 513 |
| JSON test data | 151 | 6,073 |
| **Source code and JSON data** | **276** | **20,637** |

The remaining 28 files comprise 17 images and 11 configuration, documentation and license files. They count toward the file total only.

Both totals exclude files ignored by Git, including build output and logs. They also exclude the bundled third-party file [DiffMatchPatch.java](src/main/java/comparison/DiffMatchPatch.java), which brings the repository total to 305 tracked files.

## Architecture

The browser uses HTML, CSS and JavaScript to communicate with a Spring Boot application. The controllers share one processing state. Elasticsearch stores paths, ensembles, lists and links.

| Location | Role |
| --- | --- |
| [webapp](src/main/java/webapp/) | Spring Boot entry point and HTTP controllers for input, output, data inspection and settings |
| [main/Main.java](src/main/java/main/Main.java) | Initialization, character processing and a separate console example |
| `src/main/java/{comparison,consciousness,magnetization,reflexion,register}` | Sequence comparison, current state, pattern retrieval, prediction and recording |
| [db](src/main/java/db/) | Data structures, Elasticsearch client and database operations |
| [mappings](mappings/) and [queries](queries/) | JSON index definitions and query templates used by Elasticsearch |
| [scriptspainless](src/main/java/tools/scriptspainless/) | Elasticsearch Painless scripts embedded in Java source files |
| [static](src/main/resources/static/) | Browser interface and image assets |
| [tests_jsons](tests_jsons/) | JSON test data for individual processing stages, including addition and multiplication scenarios |

## Historical build and launch

> **Use an isolated, disposable local Elasticsearch instance.** Both startup and the interface's reset action attempt to delete and recreate `jaycee_path`, `jaycee_ensemble`, `jaycee_cl` and `jaycee_list`. The application also overwrites `logs/logs.txt`, which can contain input text. Keep the application off public networks.

The following steps translate the [original instructions](doc_readme_how_to_run.txt) and add setup details from the source. **The build and launch have not been verified.**

### Environment and dependencies

- Eclipse with Java and Maven support (m2e). The [Maven project](pom.xml) is named `Jaycee_01`, version `0.0.1-SNAPSHOT`.
- A JDK compatible with [Spring Boot 3.1.0](https://docs.spring.io/spring-boot/docs/3.1.0/reference/html/getting-started.html#getting-started.system-requirements), which requires Java 17 or later. The archived Eclipse settings target Java 8, and the POM specifies no compiler release. The original runtime JDK is unknown. A fresh import may require a local JDK or compiler setting adjustment.
- A separately installed Elasticsearch server. [Client.java](src/main/java/db/operations/Client.java) connects over HTTP to `localhost:9200` using credentials supplied in `Main.init()`. The server version and account setup are undocumented. The account needs permission to manage the four indices and read and write their contents.
- A web browser. The interface is served by Spring Boot.

The POM declares Spring Boot Starter Web 3.1.0, Elasticsearch Java and REST clients 8.7.0, Apache HttpClient 4.5.13, Jackson Databind 2.12.3, json-flattener 0.16.4, org.json 20230227, Commons BeanUtils 1.9.4 and Nashorn Core 15.4.

### Original Eclipse workflow

1. Open a command prompt in the Elasticsearch installation directory. Run `bin/ElasticSearch` as recorded in the original notes and wait for initialization.
2. Open `Jaycee_01` in Eclipse. For a fresh import, select **Existing Maven Projects**, choose the directory containing `pom.xml`, and let m2e resolve dependencies and Eclipse build the project.
3. Use the project root as the working directory. Create a writable `logs/` directory if needed. Git excludes it from the archive. Jaycee reads JSON mappings, query templates and embedded Painless scripts directly from disk.
4. Open [WebApp.java](src/main/java/webapp/WebApp.java) and run `webapp.WebApp` as a Java application. The original notes spell the filename `Webapp.java`. The POM does not configure Spring Boot executable JAR packaging.
5. Open [http://localhost:8080/](http://localhost:8080/) and enter text.

If port 8080 is occupied on Windows, run `netstat -ano | findstr :8080` and identify the listening process by its PID. Close it normally if appropriate. The original notes give `taskkill /F /PID <PID>` as a fallback. Only force-stop a process you recognize and can safely terminate.

## Author and rights

**Cédric Jaubert** · [All rights reserved](LICENSE). The original Jaycee code is available for viewing and portfolio purposes only. This is not an open-source release.

Third-party materials remain subject to their own terms. Jaycee uses the bundled Diff Match Patch implementation to compare text. [DiffMatchPatch.java](src/main/java/comparison/DiffMatchPatch.java) credits Neil Fraser and carries a 2018 copyright notice from the diff-match-patch Authors under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). The Jaycee license does not override those terms or grant rights to third-party dependencies or artwork.
