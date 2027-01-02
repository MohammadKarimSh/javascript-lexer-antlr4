# تقرير مشروع مترجمات JavaScript

يعالج المشروع ملف JavaScript على ثلاث مراحل باستخدام Java وANTLR. الناتج تمثيل بنيوي للشيفرة، ولا يشغّل البرنامج. يقتصر الدعم على البنى التي تقبلها قواعد المشروع.

## ١. التحليل المعجمي

تحدد قواعد [JavaScriptLexer.g4](../src/main/antlr4/JavaScriptLexer.g4) أنواع الرموز. يقرأ LexerRunner النص ويملأ CommonTokenStream. يلتقط LexicalErrorListener أخطاء المحلل، ويفحص TokenErrorChecker الرموز المخصصة للحالات الخاطئة مثل الأعداد غير الصالحة والنصوص غير المغلقة. يوقف ParserRunner المعالجة عند وجود خطأ معجمي لتجنب ظهور أخطاء نحوية تابعة له.

في التعليمة `let s = a + b;` يتلقى المحلل النحوي الكلمة let والمعرّف s وعلامة الإسناد والمعرّفين a وb وبينهما معامل الجمع ثم الفاصلة المنقوطة. يحتفظ كل رمز بموقعه في المصدر.

## ٢. التحليل النحوي

تجمع [JavaScriptParser.g4](../src/main/antlr4/JavaScriptParser.g4) قواعد التعليمات والتعابير والدوال والتحكم والأصناف والوحدات. تبدأ القراءة من program وتنتهي عند EOF. تستعين القواعد بـ JavaScriptParserBase لفحص السياق، مثل وجود فاصل سطر بعد return. تحدد أولوية بدائل expression بنية العمليات، فيصبح الضرب أعمق من الجمع في `a + b * c`.

تحتفظ شجرة التحليل بقواعد وسيطة مثل statement وعلامات الترقيم. يمكن فحصها باستخدام `--parse-tree` أو عرضها كاملة باستخدام `--full` أو عرضها بصيغة أقواس باستخدام `--lisp`. يجمع ParseErrorListener الأخطاء ويطبع السطر والعمود. عند وجود خطأ ينتهي البرنامج برمز خروج 1 قبل استدعاء باني الشجرة المجردة.

## ٣. بناء الشجرة المجردة

يولّد الخيار `-visitor` واجهة زيارة من وسوم البدائل. يحمل كل بديل اسماً مميزاً لتجنب التعارض مع أسماء القواعد. مثلاً يختار SumExpr عملية جمع أو طرح، ويقرأ visitSumExpr المعامل من op ويزور التعبيرين ليبني BinaryExpression. تنفّذ [ASTBuilder](../src/main/java/com/compiler/ast/ASTBuilder.java) توابع الزيارة لكل الوسوم. تعيد القواعد الوسيطة نتيجة ابنها، وتجمع Siblings القوائم مؤقتاً حتى تضعها العقدة الأم في الحقل المناسب.

### مخطط UML لنمط Composite

يعرض المخطط عينة من [صفوف العقد](../src/main/java/com/compiler/ast/Nodes.java). يشير المثلث إلى الأب المجرد، ويشير المعين الممتلئ إلى احتواء العقدة على أبنائها.

```mermaid
classDiagram
    class ASTNode {
        <<abstract>>
        +prettyPrint(String indent) String
    }
    class Identifier {
        +String name
    }
    class Literal {
        +String value
    }
    class Program {
        +List~ASTNode~ body
    }
    class VariableDeclaration {
        +String kind
        +List~ASTNode~ declarations
    }
    class VariableDeclarator {
        +ASTNode id
        +ASTNode init
    }
    class BinaryExpression {
        +String operator
        +ASTNode left
        +ASTNode right
    }
    ASTNode <|-- Program
    ASTNode <|-- VariableDeclaration
    ASTNode <|-- VariableDeclarator
    ASTNode <|-- BinaryExpression
    ASTNode <|-- Identifier
    ASTNode <|-- Literal
    Program *-- "0..*" ASTNode : body
    VariableDeclaration *-- "1..*" ASTNode : declarations
    VariableDeclarator *-- "1" ASTNode : id
    VariableDeclarator *-- "0..1" ASTNode : init
    BinaryExpression *-- "2" ASTNode : left and right
```

### مثال على الشجرة الناتجة

```js
let s = a + b;
```

```mermaid
flowchart TD
    P[Program] -->|"body[0]"| D["VariableDeclaration · kind = let"]
    D -->|"declarations[0]"| V[VariableDeclarator]
    V -->|id| S["Identifier · s"]
    V -->|init| B["BinaryExpression · operator = +"]
    B -->|left| A["Identifier · a"]
    B -->|right| C["Identifier · b"]
```

### قرارات التصميم

- يحمل Identifier اسم المعرّف، وتحتفظ Literal بنص القيمة الأصلي حتى تبقى الصيغ العددية وعلامات اقتباس النصوص واضحة.
- يظهر أثر let في kind وأثر async في حقل منطقي. تحدد الأقواس التجميع، وتختفي بعد تحديد العلاقات. في `1 + 2 + 3` يمثّل الابن الأيسر عملية `1 + 2` كاملة.
- يستخدم الاستدعاء callee وarguments وفق ESTree. يميز computed بين `a[i]` و`a.i`. تمثيل المشروع قريب من ESTree مع بعض الاختلافات مثل جمع أجزاء القالب في parts وحفظ القيم بنصها الأصلي.
- تمثل null غياب حقل اختياري مثل init في `let y;` أو خانة فارغة في مصفوفة. تمثل [] قائمة فارغة مثل معاملات دالة بلا مدخلات.
- تستدعي كل عقدة prettyPrint لأبنائها بإزاحة أكبر. تُطبع أسماء الحقول لتمييز أدوار الأبناء حتى لو كانوا من النوع نفسه.

## التشغيل والتحقق

من جذر المستودع باستخدام Java 21 على Linux يمكن تنفيذ الأوامر التالية.

```bash
bash scripts/build-parser.sh
java -cp 'build/classes:lib/*' com.compiler.parser.Main examples/ast/valid/01-basic.js
bash scripts/run-parser-tests.sh
bash scripts/run-ast-tests.sh
```

يقارن اختبار AST الخرج كاملاً ورمز الخروج مع المتوقع. بجانب كل ملف مصدر في [الأمثلة الصحيحة](../examples/ast/valid) و[الأمثلة الخاطئة](../examples/ast/invalid) ملف txt يحمل الاسم نفسه.

| المثال | ما يفحصه |
|---|---|
| 01-basic | التصريحات والدوال وأولوية العمليات والربط اليساري |
| 02-flow | الشروط والحلقات والاستثناءات وترتيب حالات switch |
| 03-functions | الدوال السهمية وawait والتفكيك والمصفوفات والقوالب |
| 04-classes | الوراثة والحقول الخاصة والتوابع الساكنة |
| 05-modules | الاستيراد والتصدير والاستيراد الديناميكي |
| 01-init و02-if | غياب قيمة الإسناد أو قوس الإغلاق ومنع بناء الشجرة |

التحقق الدلالي الاختياري من التصريح المكرر أو استخدام اسم قبل التصريح به خارج نطاق هذه النسخة.
