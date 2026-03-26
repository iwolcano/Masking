## Cursor Cloud specific instructions

### Project overview

NBMasker is a Java data masking/anonymization library designed as a plugin for Alibaba DataX. It is a pure Java library (no web server, no database, no containers). See `README.md` for full documentation.

### Build commands

- `mvn compile` — compile
- `mvn test` — run tests (no tests exist yet; `src/test/` does not exist)
- `mvn package` — build JAR with dependencies at `target/Masking-1.0-SNAPSHOT-jar-with-dependencies.jar`

### DataX stub dependencies

The project depends on three `provided`-scope SNAPSHOT artifacts (`datax-common`, `datax-core`, `datax-transformer`) that are **not published to Maven Central**. The update script runs `scripts/install-datax-stubs.sh` to install minimal stub JARs into the local Maven repository so compilation succeeds. These stubs only provide the interfaces/classes referenced by the adapter layer; they are **not** the real DataX runtime.

### Running the library

The library has no standalone server. To exercise its core functionality, compile a small Java program against the fat JAR:

```bash
mvn package -q
cat > /tmp/Demo.java << 'EOF'
import com.nbpromax.masking.factory.MaskerFactory;
import com.nbpromax.masking.contract.Masker;
public class Demo {
    public static void main(String[] args) {
        MaskerFactory factory = MaskerFactory.getInstance();
        Masker m = factory.getMasker("phone", "{\"phonenumber\": {\"prefix\": {\"keep\": true}}}");
        System.out.println(m.mask("13812345678"));
    }
}
EOF
javac -cp target/Masking-1.0-SNAPSHOT-jar-with-dependencies.jar /tmp/Demo.java -d /tmp
java -cp "/tmp:target/Masking-1.0-SNAPSHOT-jar-with-dependencies.jar" Demo
```

### Gotchas

- JDK 21 is installed; the project targets Java 8 source/target. Compilation produces deprecation warnings but succeeds.
- Maven is installed via `sudo apt-get install -y maven` (3.8.7). The update script handles this.
