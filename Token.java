
// Token.java o dentro de un archivo Main/AnalizadorLexico
class Token {
  int token; // Código del token (e.g., 100 para ID, 202 para 'integer')
  int line; // Número de línea donde se encontró el token
  String lexema; // Texto real del token (e.g., "miVariable", "123")
  Token next; // Puntero al siguiente token en la lista enlazada

  public Token(int token, int line, String lexema) {
    this.token = token;
    this.line = line;
    this.lexema = lexema;
    this.next = null; // Inicialmente no hay siguiente token
  }
}