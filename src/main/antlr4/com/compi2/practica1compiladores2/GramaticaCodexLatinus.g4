grammar GramaticaCodexLatinus;

// PARSER

program:
    seccionVariables?
    /*seccionFunciones?
    seccionMain*/
    EOF
    ;

seccionVariables:
    SECCIONVARIABLE MAYOR declaracion+
    ;


declaracion:
    declaracionVariable
    /*| declaracionArreglo
    | declaracionStruct
    */
    ;

declaracionVariable:
    ESTO ID DOSPUNTOS tipoDato (expresion)? PUNTO_COMA
    ;

tipoDato:
    NUMEROS
    | DECIMALIS
    | TEXTUM
    | LITTERA
    | VERUM
    | FALSUS
    ;


/*EXPRESION UTILIZANDO LA PRECEDENCIA*/

expresion:
    expresionOr
    ;

expresionOr:
    expresionAnd (OR expresionAnd)*
    ;

expresionAnd:
    expresionIgualdad (AND expresionIgualdad)*
    ;

expresionIgualdad:
    expresionRelacional ((COMPARACION | DIFERENCIA) expresionRelacional)*
    ;

expresionRelacional:
    expresionAditiva ((MENOR | MAYOR) expresionAditiva)*
    ;

expresionAditiva:
    expresionMultiplicativa ((MAS | RESTA) expresionMultiplicativa)*
    ;

expresionMultiplicativa:
    expresionUnaria ((MULTIPLICACION | DIVISION) expresionUnaria)*
    ;

expresionUnaria:
    (NEGACION | RESTA) expresionUnaria
    | expresionPrimaria
    ;

expresionPrimaria:
    literal
    | llamadaFuncion
    | ID acceso* (INCREMENTO | DECREMENTO)?
    | PARENTESIS_ABRE expresion PARENTESIS_CIERRA
    ;

acceso:
    CORCHETE_ABRE expresion CORCHETE_CIERRA
    | PUNTO ID
    ;

literal:
    ENTERO
    | DECIMAL
    | COMILLAS
    | COMILLASSIMPLES
    | VERUM
    | FALSUS
    ;

llamadaFuncion:
    ID PARENTESIS_ABRE listaArgumentos? PARENTESIS_CIERRA
    ;

listaArgumentos:
    expresion (COMA expresion)*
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

/*SIGNOS ESPECIALES*/
MENORLEER: '<<';
MAYORIMPRIMIR: '>>';
COMILLAS: '"' (ESC | ~["\\])* '"';
fragment ESC: '\\' . ;
COMILLASSIMPLES: '\'' ~['\r\n] '\'';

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

/*STRUCT*/
STRUCT: 'structura';
FINIS: 'finis';

/*CONDICIONALES*/
SI: 'si';
ALITER: 'aliter';

/*CICLOS*/
DUM: 'dum'; /*CICLO SIMPLE*/
FACERE: 'facere'; /*CICLO DO-WHILE*/
PER: 'per'; /*CICLO CON ITERADOR*/
PERGE: 'perge'; /*CONTINUE*/
INTERRUMPE: 'interrumpe'; /*BREAK*/

/*FUNCIONES*/
ACTIO: 'actio'; /*FUNCION SIN RETORNO*/
RATIO: 'ratio'; /*FUNCION CON RETORNO*/
REDDERE: 'reddere'; /*RETURN*/

/*VARIABLES*/
ESTO: 'esto';
SERIES: 'series';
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
