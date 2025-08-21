public class Main {
  // En esta clase main solo se corre las funciones para el programa
  public static void main(String[] args) {
    AnalizadorLexico lexico = new AnalizadorLexico();
    lexico.runAnalisis();

    // El sintáctico recibe los tokens del léxico
    Sintactico sintactico = new Sintactico();
    sintactico.p = lexico.head; // ← IMPORTANTE: conectar tokens

    // El semántico también recibe los tokens del léxico
    Semantico semantico = new Semantico();
    semantico.analisisSemantico(lexico.head); // ← IMPORTANTE: mismo head

  }
}
