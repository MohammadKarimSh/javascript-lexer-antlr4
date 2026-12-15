parser grammar FunctionRules;
import JavaScriptStatements;

// =====================================================
// 1. Function Declaration
// =====================================================

functionDeclaration
locals [boolean generator = false, boolean entered = false]
    : FUNCTION (MUL {$generator = true;})?
      IDENTIFIER formalParameters
      {
          enterFunctionContext(false, $generator);
          $entered = true;
      }
      functionBody
    ;
finally {
    if ($entered) {
        exitFunctionContext();
    }
}

// =====================================================
// 2. Function Expression
// =====================================================

functionExpression
locals [boolean generator = false, boolean entered = false]
    : FUNCTION (MUL {$generator = true;})?
      IDENTIFIER? formalParameters
      {
          enterFunctionContext(false, $generator);
          $entered = true;
      }
      functionBody
    | asyncFunctionExpression
    ;
finally {
    if ($entered) {
        exitFunctionContext();
    }
}

// =====================================================
// 3. Function Parameters
// =====================================================

// Parentheses are part of formalParameters. The reusable list rule omits
// them so ExpressionRules can also use it for object methods/properties.
formalParameters
    : LPAREN formalParameterList? RPAREN
    ;

formalParameterList
    : restParameter
    | formalParameter (COMMA formalParameter)*
      (COMMA restParameter | COMMA)?
    ;

// bindingTarget and binding patterns are owned by JavaScriptStatements.g4.
// expression is owned by ExpressionRules.g4.
formalParameter
    : bindingTarget (ASSIGN expression)?
    ;

restParameter
    : ELLIPSIS bindingTarget
    ;

// =====================================================
// 4. Function Body
// =====================================================

// statementList is supplied by the main JavaScriptParser grammar.
functionBody
    : LBRACE statementList? RBRACE
    ;

// =====================================================
// 5. Arrow Functions
// =====================================================

arrowFunction
locals [boolean entered = false]
    : {asyncAhead()}? IDENTIFIER arrowParameters ARROW
      {
          enterFunctionContext(true, false);
          $entered = true;
      }
      arrowBody
        # AsyncArrowFunction

    | arrowParameters ARROW
      {
          enterFunctionContext(false, false);
          $entered = true;
      }
      arrowBody
        # OrdinaryArrowFunction
    ;
finally {
    if ($entered) {
        exitFunctionContext();
    }
}

arrowParameters
    : bindingIdentifier
    | formalParameters
    ;

arrowBody
    : functionBody
    | expression
    ;

// =====================================================
// 6. Async Functions
// =====================================================

asyncFunctionDeclaration
locals [boolean generator = false, boolean entered = false]
    : {asyncAhead()}? IDENTIFIER FUNCTION
      (MUL {$generator = true;})?
      IDENTIFIER formalParameters
      {
          enterFunctionContext(true, $generator);
          $entered = true;
      }
      functionBody
    ;
finally {
    if ($entered) {
        exitFunctionContext();
    }
}

asyncFunctionExpression
locals [boolean generator = false, boolean entered = false]
    : {asyncAhead()}? IDENTIFIER FUNCTION
      (MUL {$generator = true;})?
      IDENTIFIER? formalParameters
      {
          enterFunctionContext(true, $generator);
          $entered = true;
      }
      functionBody
    ;
finally {
    if ($entered) {
        exitFunctionContext();
    }
}

// =====================================================
// 7. IIFE and Higher-Order Calls
// =====================================================

// No dedicated parser rules are needed here:
// - IIFEs such as (function () {})() and ((x) => x)() are parsed by
//   ExpressionRules.expression's generic `expression arguments` alternative.
// - Higher-order calls such as items.map(callback) use the same call rule;
//   whether the callee accepts/returns functions is semantic, not syntactic.
//
// functionExpression includes asyncFunctionExpression above so async function
// expressions can also appear inside parentheses and be called as IIFEs.