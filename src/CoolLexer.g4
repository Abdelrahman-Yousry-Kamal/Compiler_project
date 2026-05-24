lexer grammar CoolLexer;

tokens {
    TYPEID, OBJECTID, BOOL_CONST, INT_CONST, STR_CONST,
    LPAREN, RPAREN, COLON, ATSYM, SEMICOLON, COMMA,
    PLUS, MINUS, STAR, SLASH, TILDE, LT, EQUALS,
    LBRACE, RBRACE, DOT, DARROW, LE, ASSIGN,
    CLASS, ELSE, FI, IF, IN, INHERITS, LET, LOOP,
    POOL, THEN, WHILE, CASE, ESAC, OF, NEW, ISVOID, NOT
}

CLASS       : C L A S S ;
ELSE        : E L S E ;
FI          : F I ;
IF          : I F ;
IN          : I N ;
INHERITS    : I N H E R I T S ;
LET         : L E T ;
LOOP        : L O O P ;
POOL        : P O O L ;
THEN        : T H E N ;
WHILE       : W H I L E ;
CASE        : C A S E ;
ESAC        : E S A C ;
OF          : O F ;
NEW         : N E W ;
ISVOID      : I S V O I D ;
NOT         : N O T ;

BOOL_CONST  : ('t' R U E) | ('f' A L S E) ;
SELF        : 'self' ;
SELF_TYPE   : 'SELF_TYPE' ;

TYPEID      : [A-Z][a-zA-Z0-9_]* ;
OBJECTID    : [a-z][a-zA-Z0-9_]* ;

INT_CONST   : [0-9]+ ;

STR_CONST   : '"' (~["\n] | '\\' .)*? '"' ;

DARROW      : '=' '>' ;
LE          : '<' '=' ;
ASSIGN      : '<' '-' ;
SEMICOLON   : ';' ;
LPAREN      : '(' ;
RPAREN      : ')' ;
COLON       : ':' ;
ATSYM       : '@' ;
COMMA       : ',' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
SLASH       : '/' ;
TILDE       : '~' ;
LT          : '<' ;
GT          : '>' ;
EQUALS      : '=' ;
LBRACE      : '{' ;
RBRACE      : '}' ;
DOT         : '.' ;

WS          : [ \t\r\n\f]+ -> skip ;
LINE_COMMENT: '--' .*? '\n' -> skip ;
COMMENT     : '(*' (COMMENT | .)*? '*)' -> skip ;

ERROR       : . ;

fragment A : [aA] ;
fragment B : [bB] ;
fragment C : [cC] ;
fragment D : [dD] ;
fragment E : [eE] ;
fragment F : [fF] ;
fragment G : [gG] ;
fragment H : [hH] ;
fragment I : [iI] ;
fragment J : [jJ] ;
fragment K : [kK] ;
fragment L : [lL] ;
fragment M : [mM] ;
fragment N : [nN] ;
fragment O : [oO] ;
fragment P : [pP] ;
fragment Q : [qQ] ;
fragment R : [rR] ;
fragment S : [sS] ;
fragment T : [tT] ;
fragment U : [uU] ;
fragment V : [vV] ;
fragment W : [wW] ;
fragment X : [xX] ;
fragment Y : [yY] ;
fragment Z : [zZ] ;