parser grammar CoolParser;

options {
    tokenVocab = CoolLexer;
}

program : class_list EOF ;

class_list : (class_def SEMICOLON)+ ;

class_def : CLASS TYPEID (INHERITS TYPEID)? LBRACE feature_list RBRACE ;

feature_list : (feature SEMICOLON)* ;

feature
    : OBJECTID LPAREN formal_list? RPAREN COLON TYPEID LBRACE expr RBRACE
    | OBJECTID COLON TYPEID (ASSIGN expr)?
    ;

formal_list : formal (COMMA formal)* ;

formal : OBJECTID COLON TYPEID ;

expr
    : expr (ATSYM TYPEID)? DOT OBJECTID LPAREN (expr (COMMA expr)*)? RPAREN
    | OBJECTID LPAREN (expr (COMMA expr)*)? RPAREN
    | TILDE expr
    | ISVOID expr
    | expr (STAR | SLASH) expr
    | expr (PLUS | MINUS) expr
    | expr (LT | LE | EQUALS) expr
    | NOT expr
    | OBJECTID ASSIGN expr
    | IF expr THEN expr ELSE expr FI
    | WHILE expr LOOP expr POOL
    | LBRACE (expr SEMICOLON)+ RBRACE
    | LET let_binding (COMMA let_binding)* IN expr
    | CASE expr OF case_branch+ ESAC
    | NEW TYPEID
    | LPAREN expr RPAREN
    | OBJECTID
    | INT_CONST
    | STR_CONST
    | BOOL_CONST
    ;

let_binding : OBJECTID COLON TYPEID (ASSIGN expr)? ;



case_branch : OBJECTID COLON TYPEID DARROW expr SEMICOLON ;