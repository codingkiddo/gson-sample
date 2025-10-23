# gson-sample

Ready-to-run Google Gson examples with JUnit tests.

## Prereqs
- Java 21+
- Maven 3.9+

## Run
```bash
mvn -q test
# or run the demo app
mvn -q -DskipTests package && java -cp target/gson-sample-1.0.0-SNAPSHOT.jar:$(mvn -q -Dexec.classpathScope=runtime -DincludeScope=runtime -Dexec.executable=echo --non-recursive org.codehaus.mojo:exec-maven-plugin:3.5.1:exec -Dexec.args='%classpath') --add-opens java.base/java.time=ALL-UNNAMED com.codingkiddo.gsonsample.App

USE JVM flag --add-opens java.base/java.time=ALL-UNNAMED


```
