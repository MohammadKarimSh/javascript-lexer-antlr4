parser grammar FunctionRules;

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
    ;
finally {
    if ($entered) {
        exitFunctionContext();
    }
}

// =====================================================
// 3. Function Parameters
// =====================================================
formalParameters
    : LPAREN
      (
          restParameter
        | formalParameter (COMMA formalParameter)*
          (COMMA restParameter | COMMA)?
      )?
      RPAREN
    ;

formalParameter
    : bindingPattern (ASSIGN singleExpression)?
    ;

restParameter
    : ELLIPSIS bindingPattern
    ;
// =====================================================
// 4. Binding Patterns / Destructuring
// =====================================================

bindingPattern
    : IDENTIFIER
    | objectBindingPattern
    | arrayBindingPattern
    ;

objectBindingPattern
    : LBRACE
      (
          restBindingProperty
        | objectBindingProperty
          (COMMA objectBindingProperty)*
          (COMMA restBindingProperty | COMMA)?
      )?
      RBRACE
    ;

objectBindingProperty
    : IDENTIFIER COLON bindingElement
    | IDENTIFIER (ASSIGN singleExpression)?
    ;

restBindingProperty
    : ELLIPSIS IDENTIFIER
    ;

arrayBindingPattern
    : LBRACKET
      (bindingElement? COMMA)*
      (bindingElement | restBindingElement)?
      RBRACKET
    ;

bindingElement
    : bindingPattern (ASSIGN singleExpression)?
    ;

restBindingElement
    : ELLIPSIS IDENTIFIER
    ;

// =====================================================
// 5. Function Body
// =====================================================

functionBody
    : LBRACE statementList? RBRACE
    ;

// =====================================================
// 6. Arrow Functions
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
    : IDENTIFIER
    | formalParameters
    ;

arrowBody
    : functionBody
    | singleExpression
    ;

// =====================================================
// 7. Async Functions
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
// 8. IIFE
// =====================================================

iifeExpression
    : LPAREN
      (asyncFunctionExpression
      | functionExpression
      | arrowFunction)
      RPAREN
      LPAREN iifeArguments? RPAREN
    ;

iifeArguments
    : singleExpression (COMMA singleExpression)*
    ;

// =====================================================
// 9. Higher-Order Function Calls
// Temporary until ExpressionRules integration
// =====================================================

higherOrderCallExpression
    : higherOrderCallee LPAREN higherOrderArguments? RPAREN
    ;

higherOrderCallee
    : IDENTIFIER (DOT IDENTIFIER)*
    ;

higherOrderArguments
    : singleExpression (COMMA singleExpression)*
    ;