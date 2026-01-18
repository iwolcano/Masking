# NBMasker 数据仿真脱敏工具

一个基于Java的数据仿真脱敏工具，专为DataX框架设计（其他数据处理平台可以使用自定义函数的方式接入），支持多种数据类型的一致性仿真脱敏处理。

## 项目简介

NBProMax Masking是一个企业级数据脱敏解决方案，提供了丰富的脱敏算法和灵活的配置选项。该工具基于一致性种子算法，确保相同输入始终产生相同的脱敏结果，适用于数据仓库、测试环境和数据分析场景。

## 核心特性

- **一致性脱敏**: 基于种子算法，相同输入产生相同输出
- **丰富的数据类型支持**: 支持身份证、手机号、邮箱、MAC地址、车牌号等20+种数据类型
- **DataX框架集成**: 无缝集成阿里巴巴DataX数据同步框架
- **灵活配置**: 支持JSON格式的细粒度配置选项
- **高性能**: 基于缓存机制和反射优化，支持大规模数据处理
- **扩展性强**: 基于注解的插件化架构，易于扩展新的脱敏类型

## 技术栈

- **Java**: JDK 8+
- **构建工具**: Maven 3.6+
- **核心依赖**:
  - DataX Framework (0.0.1-SNAPSHOT)
  - Jackson (2.17.2) - JSON处理
  - FastJSON2 (2.0.49) - JSON处理
  - Apache Commons Lang3 (3.14.0)
  - Pinyin4j (2.5.1) - 中文拼音处理
  - Reflections (0.10.2) - 反射扫描
  - SLF4J + Logback - 日志框架

## 安装部署

### 1. 编译项目

```bash
# 克隆项目
git clone https://github.com/iwolcano/Masking.git
cd Masking

# 编译打包
mvn clean package
```

编译完成后会生成 `target/Masking-1.0-SNAPSHOT-jar-with-dependencies.jar`

### 2. DataX集成配置

#### 2.1 修改DataX启动脚本

编辑 `$DATAX_HOME/bin/datax.py`，在第32行左右修改CLASS_PATH配置：

```python
if isWindows():
    codecs.register(lambda name: name == 'cp65001' and codecs.lookup('utf-8') or None)
    CLASS_PATH = ("%s/lib/*") % (DATAX_HOME)
else:
    # 原配置：CLASS_PATH = ("%s/lib/*:.") % (DATAX_HOME)
    # 新配置：添加脱敏工具jar包路径
    CLASS_PATH = ("%s/local_storage/transformer/nbMasker/Masking-1.0-SNAPSHOT-jar-with-dependencies.jar:%s/lib/*:.") % (DATAX_HOME, DATAX_HOME)
```

#### 2.2 部署脱敏工具

在DataX安装目录下创建目录结构：

```bash
mkdir -p $DATAX_HOME/local_storage/transformer/nbMasker/
```

复制文件到目标目录：

```bash
# 复制jar包
cp target/Masking-1.0-SNAPSHOT-jar-with-dependencies.jar $DATAX_HOME/local_storage/transformer/nbMasker/

# 创建transformer配置文件
cat > $DATAX_HOME/local_storage/transformer/nbMasker/transformer.json << EOF
{
    "name": "nbMasker",
    "class": "com.nbpromax.mask.adapter.datax.NBMasker"
}
EOF
```

## 使用说明

### DataX任务配置示例

```json
{
  "job": {
    "setting": {
      "speed": {
        "channel": 8
      }
    },
    "content": [
      {
        "reader": {
          "name": "mysqlreader",
          "parameter": {
            "username": "root",
            "password": "******",
            "splitPk": "num",
            "column": [
              "num", "name",  "address"
            ],
            "connection": [
              {
                "table": ["user_info_large"],
                "jdbcUrl": ["jdbc:mysql://localhost:3306/masking"]
              }
            ]
          }
        },
        "writer": {
          "name": "mysqlwriter",
          "parameter": {
            "username": "root",
            "password": "******",
            "column": [
              "num", "name",  "address"
            ],
            "preSql": ["TRUNCATE TABLE user_info_large2;"],
            "batchSize": 5000,
            "connection": [
              {
                "jdbcUrl": "jdbc:mysql://localhost:3306/masking",
                "table": ["user_info_large2"]
              }
            ]
          }
        },
        "transformer": [
          {
            "name": "nbMasker",
            "parameter": {
              "columnIndex": 1,
              "paras": ["chineseName","{\"chinesename\": {\"surname\": {\"keep\": true}}}"]
            }
          }
        ]

      }
    ]
  }
}
```

### 独立使用示例

```java
import com.nbpromax.masking.factory.MaskerFactory;
import com.nbpromax.masking.contract.Masker;

public class MaskingExample {
  public static void main(String[] args) {
    MaskerFactory factory = MaskerFactory.getInstance();

    // 手机号脱敏
    Masker phoneMasker = factory.getMasker("phone",
            "{\"phonenumber.prefix.keep\":true}");
    String maskedPhone = phoneMasker.mask("13812345678");
    System.out.println("原手机号: 13812345678");
    System.out.println("脱敏后: " + maskedPhone);

    // 身份证脱敏
    Masker idCardMasker = factory.getMasker("chineseIdCard",
            "{\"idcard.addr.keep\":true,\"idcard.birth.keep\":false}");
    String maskedIdCard = idCardMasker.mask("110101199001011234");
    System.out.println("原身份证: 110101199001011234");
    System.out.println("脱敏后: " + maskedIdCard);
  }
}
```

## 支持的数据类型

### 基础数据类型

| 类型 | 标识符 | 别名 | 描述 |
|------|--------|------|------|
| 数字 | `number` | `num`, `numeric` | 数字脱敏，支持范围和长度控制 |
| 字母数字 | `alphanumeric` | `alphaNum`, `letterDigit` | 字母数字混合脱敏 |
| 日期时间 | `datetime` | - | 日期时间脱敏，支持格式转换和偏移 |
| IP地址 | `ip` | `ipaddr`, `ipaddress` | IPv4/IPv6地址脱敏 |
| MAC地址 | `mac` | `macaddr`, `macaddress` | MAC地址脱敏，支持前缀保留 |
| 地址 | `address` | `addr`, `location` | 地址信息脱敏 |

### 组合数据类型

| 类型 | 标识符 | 别名 | 描述 |
|------|--------|------|------|
| 中文姓名 | `chineseName` | `cnName`, `nameMasker` | 中文姓名脱敏，支持姓氏保留 |
| 身份证号 | `chineseIdCard` | `idCard`, `idNumber` | 身份证号脱敏，保持格式合法性 |
| 手机号 | `phone` | `phoneNumber`, `mobile` | 手机号脱敏，支持前缀保留 |
| 邮箱 | `email` | `mail`, `emailAddress` | 邮箱脱敏，支持域名保留 |
| 银行卡号 | `bankcard` | `bankCard`, `cardNumber` | 银行卡号脱敏，支持BIN码保留 |
| 车牌号 | `licensePlate` | `plate`, `carPlate` | 车牌号脱敏，支持省份保留 |
| 护照号 | `passport` | `passportNumber` | 护照号脱敏 |
| 港澳通行证 | `hmPermit` | `passCard`, `entryPermit` | 港澳通行证脱敏 |
| 统一社会信用代码 | `uscc` | `unifiedSocialCreditCode` | 统一社会信用代码脱敏 |
| 证券代码 | `securityCode` | `secCode` | 证券代码脱敏 |
| 证券名称 | `securityName` | `security`, `secName` | 证券名称脱敏 |

## 配置选项详解
使用时需要使用层级嵌套的方式书写，将JSON配置转换为转义的字符串格式。
**正确实例：**
```json
"{\"chinesename\": {\"surname\": {\"keep\": true}}}"
```
**错误示例：**
```json
"{\"chinesename.surname.keep\": true}"

```
### 通用配置
```json
{
    "seed": 12345  // 脱敏种子，影响一致性映射
}
```

### 数字脱敏配置

```json
{
    "number.output.length": 10,     // 输出长度
    "number.output.min": 1000000,   // 最小值
    "number.output.max": 9999999    // 最大值
}
```

### 手机号脱敏配置

```json
{
    "phonenumber.prefix.keep": true,  // 是否保留前缀
    "phonenumber.tail.length": 4      // 尾号保留长度
}
```

### 身份证脱敏配置

```json
{
    "idcard.addr.keep": false,           // 是否保留地址码
    "idcard.birth.keep": false,          // 是否保留出生日期
    "idcard.seq.keep": false,            // 是否保留顺序码
    "idcard.birth.format.in": "yyyyMMdd",   // 输入日期格式
    "idcard.birth.format.out": "yyyyMMdd",  // 输出日期格式
    "idcard.birth.offset.days": 0,       // 日期偏移天数
    "idcard.birth.precision": "DAY"      // 日期精度
}
```

### 邮箱脱敏配置

```json
{
    "email.local.keep": false,   // 是否保留本地部分
    "email.domain.keep": true    // 是否保留域名部分
}
```

### MAC地址脱敏配置

```json
{
    "macaddr.preserve.prefix": 3,  // 保留前N段
    "macaddr.separator": ":"       // 分隔符
}
```

## 架构设计

### 核心组件

1. **MaskerFactory**: 脱敏器工厂，负责脱敏器的注册、缓存和实例化
2. **Masker接口**: 脱敏器核心接口，定义脱敏行为
3. **AbstractMasker**: 抽象基类，提供通用功能如种子管理
4. **CompositeMasker**: 复合脱敏器，支持复杂数据类型的拆分脱敏
5. **Configuration**: 配置管理，支持JSON格式配置解析

### 设计模式

- **工厂模式**: MaskerFactory统一管理脱敏器创建
- **策略模式**: 不同数据类型使用不同的脱敏策略
- **组合模式**: CompositeMasker支持复杂数据类型的组合脱敏
- **注解驱动**: 使用@MaskerType注解自动注册脱敏器

### 一致性算法

脱敏工具使用基于种子的一致性算法：

```java
long seed = getSeed() ^ original.hashCode();
Random random = new Random(seed);
// 基于种子生成脱敏结果
```

这确保了：
- 相同输入始终产生相同输出
- 不同输入产生不同输出
- 脱敏结果在统计上均匀分布

## 基础数据文件

项目包含多个基础数据文件，用于提供真实的脱敏数据源：

- `chinese_id_card.json`: 中国行政区划代码
- `chinese_name.json`: 中文姓名库
- `phone_number_prefix.json`: 手机号前缀库
- `email_domain.json`: 邮箱域名库
- `bank_card_bin.json`: 银行卡BIN码库
- `addr_*.json`: 地址相关数据（省市区县）
- `security.json`: 证券代码和名称库

## 扩展开发

### 添加新的脱敏类型

1. 创建脱敏器类，继承AbstractMasker或实现Masker接口
2. 添加@MaskerType注解
3. 实现mask方法
4. 添加配置常量到MaskerConfKey

示例：

```java
@MaskerType(
    value = "customType",
    aliases = {"custom"},
    description = "自定义脱敏器"
)
public class CustomMasker extends AbstractMasker {
    
    public CustomMasker(Configuration configuration) {
        super(configuration);
    }
    
    @Override
    public String mask(String original) {
        // 实现脱敏逻辑
        long seed = getSeed() ^ original.hashCode();
        // ... 脱敏处理
        return maskedValue;
    }
}
```

### 配置新的数据源

在`src/main/resources/basedata/`目录下添加JSON格式的数据文件，然后在对应的脱敏器中加载使用。

## 构建和部署

### 开发环境构建

```bash
# 编译
mvn compile

# 运行测试
mvn test

# 打包
mvn package
```

### 生产环境部署

1. 确保DataX环境已正确安装
2. 按照安装部署章节配置DataX集成
3. 验证脱敏功能正常工作
4. 监控脱敏性能和日志

## 贡献指南

### 代码规范

- 遵循Java编码规范
- 使用SLF4J进行日志记录
- 添加适当的单元测试
- 保持代码注释的完整性

### 提交流程

1. Fork项目到个人仓库
2. 创建功能分支：`git checkout -b feature/new-masker`
3. 提交代码：`git commit -m "Add new masker type"`
4. 推送分支：`git push origin feature/new-masker`
5. 创建Pull Request

### 问题反馈

- 使用GitHub Issues报告bug
- 提供详细的错误信息和复现步骤

## 许可证

本项目采用 [Apache License 2.0](LICENSE) 许可证。

## 联系方式

- 技术支持: [ivolcano@qq.com]
- 文档更新: 2026年1月

---

**注意**: 本工具仅用于合法的数据脱敏场景，使用时请遵守相关法律法规和数据保护条例。