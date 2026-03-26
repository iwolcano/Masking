#!/usr/bin/env bash
set -euo pipefail

# Creates minimal stub JARs for Alibaba DataX provided-scope SNAPSHOT dependencies
# These are not available from Maven Central and are only needed for compilation

TMPDIR=$(mktemp -d)
trap 'rm -rf "$TMPDIR"' EXIT

# --- datax-common ---
mkdir -p "$TMPDIR/datax-common/src/com/alibaba/datax/common/element"
mkdir -p "$TMPDIR/datax-common/src/com/alibaba/datax/common/exception"
mkdir -p "$TMPDIR/datax-common/src/com/alibaba/datax/common/util"

cat > "$TMPDIR/datax-common/src/com/alibaba/datax/common/element/Column.java" << 'JAVA'
package com.alibaba.datax.common.element;
public abstract class Column {
    public abstract Object getRawData();
    public abstract String asString();
}
JAVA

cat > "$TMPDIR/datax-common/src/com/alibaba/datax/common/element/Record.java" << 'JAVA'
package com.alibaba.datax.common.element;
public interface Record {
    void addColumn(Column column);
    void setColumn(int i, Column column);
    Column getColumn(int i);
    int getColumnNumber();
    int getByteSize();
    int getMemorySize();
}
JAVA

cat > "$TMPDIR/datax-common/src/com/alibaba/datax/common/element/StringColumn.java" << 'JAVA'
package com.alibaba.datax.common.element;
public class StringColumn extends Column {
    private String value;
    public StringColumn(String value) { this.value = value; }
    @Override public Object getRawData() { return value; }
    @Override public String asString() { return value; }
}
JAVA

cat > "$TMPDIR/datax-common/src/com/alibaba/datax/common/exception/DataXException.java" << 'JAVA'
package com.alibaba.datax.common.exception;
public class DataXException extends RuntimeException {
    public DataXException(String message) { super(message); }
    public static DataXException asDataXException(Object errorCode, String message) { return new DataXException(message); }
}
JAVA

cat > "$TMPDIR/datax-common/src/com/alibaba/datax/common/util/Configuration.java" << 'JAVA'
package com.alibaba.datax.common.util;
import java.io.File;
public class Configuration {
    public static Configuration from(File file) { return new Configuration(); }
    public static Configuration from(String json) { return new Configuration(); }
    public String getString(String key) { return ""; }
    public String beautify() { return "{}"; }
}
JAVA

javac -source 8 -target 8 -d "$TMPDIR/datax-common/classes" $(find "$TMPDIR/datax-common/src" -name "*.java") 2>/dev/null
jar cf "$TMPDIR/datax-common.jar" -C "$TMPDIR/datax-common/classes" .

# --- datax-transformer ---
mkdir -p "$TMPDIR/datax-transformer/src/com/alibaba/datax/transformer"

cat > "$TMPDIR/datax-transformer/src/com/alibaba/datax/transformer/Transformer.java" << 'JAVA'
package com.alibaba.datax.transformer;
import com.alibaba.datax.common.element.Record;
public abstract class Transformer {
    private String transformerName;
    public String getTransformerName() { return transformerName; }
    public void setTransformerName(String n) { this.transformerName = n; }
    public abstract Record evaluate(Record record, Object... params);
}
JAVA

cat > "$TMPDIR/datax-transformer/src/com/alibaba/datax/transformer/ComplexTransformer.java" << 'JAVA'
package com.alibaba.datax.transformer;
import com.alibaba.datax.common.element.Record;
public abstract class ComplexTransformer {
    private String transformerName;
    public String getTransformerName() { return transformerName; }
    public void setTransformerName(String n) { this.transformerName = n; }
    public abstract Record evaluate(Record record, java.util.Map<String, Object> tContext, Object... paras);
}
JAVA

javac -source 8 -target 8 -d "$TMPDIR/datax-transformer/classes" -cp "$TMPDIR/datax-common.jar" $(find "$TMPDIR/datax-transformer/src" -name "*.java") 2>/dev/null
jar cf "$TMPDIR/datax-transformer.jar" -C "$TMPDIR/datax-transformer/classes" .

# --- datax-core ---
mkdir -p "$TMPDIR/datax-core/src/com/alibaba/datax/core/util/container"
mkdir -p "$TMPDIR/datax-core/src/com/alibaba/datax/core/transport/transformer"

cat > "$TMPDIR/datax-core/src/com/alibaba/datax/core/util/container/CoreConstant.java" << 'JAVA'
package com.alibaba.datax.core.util.container;
public class CoreConstant { public static final String DATAX_STORAGE_TRANSFORMER_HOME = "/tmp/datax/local_storage/transformer"; }
JAVA

cat > "$TMPDIR/datax-core/src/com/alibaba/datax/core/util/container/JarLoader.java" << 'JAVA'
package com.alibaba.datax.core.util.container;
import java.net.URLClassLoader;
import java.net.URL;
public class JarLoader extends URLClassLoader { public JarLoader(String[] paths) { super(new URL[0], Thread.currentThread().getContextClassLoader()); } }
JAVA

cat > "$TMPDIR/datax-core/src/com/alibaba/datax/core/transport/transformer/TransformerErrorCode.java" << 'JAVA'
package com.alibaba.datax.core.transport.transformer;
public enum TransformerErrorCode { TRANSFORMER_DUPLICATE_ERROR, TRANSFORMER_NAME_ERROR, TRANSFORMER_RUN_EXCEPTION; }
JAVA

cat > "$TMPDIR/datax-core/src/com/alibaba/datax/core/transport/transformer/TransformerInfo.java" << 'JAVA'
package com.alibaba.datax.core.transport.transformer;
import com.alibaba.datax.transformer.ComplexTransformer;
public class TransformerInfo {
    private ComplexTransformer transformer; private ClassLoader classLoader; private boolean isNative;
    public ComplexTransformer getTransformer() { return transformer; }
    public void setTransformer(ComplexTransformer t) { this.transformer = t; }
    public ClassLoader getClassLoader() { return classLoader; }
    public void setClassLoader(ClassLoader c) { this.classLoader = c; }
    public boolean getIsNative() { return isNative; }
    public void setIsNative(boolean n) { this.isNative = n; }
}
JAVA

cat > "$TMPDIR/datax-core/src/com/alibaba/datax/core/transport/transformer/ComplexTransformerProxy.java" << 'JAVA'
package com.alibaba.datax.core.transport.transformer;
import com.alibaba.datax.common.element.Record;
import com.alibaba.datax.transformer.ComplexTransformer;
import com.alibaba.datax.transformer.Transformer;
import java.util.Map;
public class ComplexTransformerProxy extends ComplexTransformer {
    private Transformer realTransformer;
    public ComplexTransformerProxy(Transformer t) { this.realTransformer = t; setTransformerName(t.getTransformerName()); }
    @Override public Record evaluate(Record record, Map<String, Object> tContext, Object... paras) { return realTransformer.evaluate(record, paras); }
}
JAVA

for name in Substr Pad Replace Filter Groovy Digest; do
  lname=$(echo "$name" | tr '[:upper:]' '[:lower:]')
  cat > "$TMPDIR/datax-core/src/com/alibaba/datax/core/transport/transformer/${name}Transformer.java" << JAVA
package com.alibaba.datax.core.transport.transformer;
import com.alibaba.datax.common.element.Record;
import com.alibaba.datax.transformer.Transformer;
public class ${name}Transformer extends Transformer {
    public ${name}Transformer() { setTransformerName("dx_${lname}"); }
    @Override public Record evaluate(Record record, Object... params) { return record; }
}
JAVA
done

javac -source 8 -target 8 -d "$TMPDIR/datax-core/classes" -cp "$TMPDIR/datax-common.jar:$TMPDIR/datax-transformer.jar" $(find "$TMPDIR/datax-core/src" -name "*.java") 2>/dev/null
jar cf "$TMPDIR/datax-core.jar" -C "$TMPDIR/datax-core/classes" .

# Install all three into local Maven repo
mvn -q install:install-file -Dfile="$TMPDIR/datax-common.jar" -DgroupId=com.alibaba.datax -DartifactId=datax-common -Dversion=0.0.1-SNAPSHOT -Dpackaging=jar
mvn -q install:install-file -Dfile="$TMPDIR/datax-transformer.jar" -DgroupId=com.alibaba.datax -DartifactId=datax-transformer -Dversion=0.0.1-SNAPSHOT -Dpackaging=jar
mvn -q install:install-file -Dfile="$TMPDIR/datax-core.jar" -DgroupId=com.alibaba.datax -DartifactId=datax-core -Dversion=0.0.1-SNAPSHOT -Dpackaging=jar

echo "DataX stub JARs installed to local Maven repository."
