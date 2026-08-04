grammar GramaticaCodexLatinus;

// PARSER

program:
    seccionVariables
    /*|seccionFunciones
    |seccionMain
    */
    EOF
    ;

seccionVariables:
    SECCIONVARIABLE MAYOR declaracion
    | SECCIONVARIABLE MAYOR asignacion
    ;


declaracion:
    ID DOSPUNTOS NUMEROS
    ;

asignacion:
    ID IGUAL NUMEROS
    | ID IGUAL DECIMALIS
    ;
// LEXER

WS: [ \t\n\r]+ -> skip;

/*SUMA Y RESTA ABREVIADOS*/
INCREMENTO: '++';
DECREMENTO: '--';

/*ARITMETICOS*/
MAS: '+';
RESTA: '-';
MULTIPLICACION: '*';
DIVISION: '/';

/*RELACIONALES*/
COMPARACION: '==';
DIFERENCIA: '!=';
MENOR: '<';
MAYOR: '>';

/*LOGICOS*/
AND: '&&';
OR: '||';
NEGACION: 'non';

/*TIPOS DE DATOS*/
NUMEROS: 'numerus';
TEXTUM: 'textum';
DECIMALIS: 'decimalis';
LITTERA: 'littera';

/*BOOLEANOS*/
VERUM: 'verum';
FALSUS: 'falsus';

/*SECCIONES*/
SECCIONVARIABLE: 'VARIABILES';
SECCIONFUNCION: 'MUNERA';
SECCIONMAIN: 'MAIOR';

/*VARIABLES*/
DOSPUNTOS: ':';
ID: [a-zA-Z_][a-zA-Z_0-9]*;
ENTERO: [0-9]+;
DECIMAL: [0-9]+([.][0-9]+)?;
IGUAL: '=';

/*SIGNOS*/
LLAVE_ABRE: '{';
LLAVE_CIERRA: '}';
CORCHETE_ABRE: '[';
CORCHETE_CIERRA: ']';
PARENTESIS_ABRE: '(';
PARENTESIS_CIERRA: ')';
PUNTO_COMA: ';';
PUNTO: '.';
COMA: ',';
