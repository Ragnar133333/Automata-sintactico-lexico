public class Sintactico {
  boolean errorSintacticoEncontrado = false;
  Token p = null;

  public void sintaxAnalisis() {
    if (p != null && p.token == 200) { // Palabra reservada | program
      p = p.next;

      if (p != null && p.token == 100) { // Identificador
        p = p.next;

        if (p != null && p.token == 125) {
          p = p.next;

          if (p != null && p.token == 100) { // Identificador
            p = p.next;

            if (p != null && p.token == 119) { // Simbolo | ,
              p = p.next;

              if (p != null && p.token == 100) { // Identificador
                p = p.next;
              } else {
                errorMessage("Se esperaba un identificador en la linea " + p.line);
                errorSintacticoEncontrado = true;
              }
            }

            if (p != null && p.token == 126) {
              p = p.next;

            }
          } else {
            errorMessage("Se esperaba un identificador en la linea " + p.line);
            errorSintacticoEncontrado = true;
          }

        }

        if (p != null && p.token == 120) {
          p = p.next;

          if (p != null && validateSentence()) {
            while (p != null && !errorSintacticoEncontrado && p.token != 206) {
              bloque();
            }

            if (p != null && p.token == 118) {
              p = p.next;
            } else {
              errorMessage("Se esperaba un '.' despues de end.");
              errorSintacticoEncontrado = true;
            }
          } else {
            errorSintacticoEncontrado = true;
            errorMessage("Identificador no valido en linea " + p.line);
          }
        } else {
          errorSintacticoEncontrado = true;
          errorMessage("Se esperaba ';' Linea " + p.line);
        }
      } else {
        errorMessage("Se esperaba un identificador en la linea " + p.line);
        errorSintacticoEncontrado = true;
      }
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Se esperaba la palabra reservada 'program' Linea " + p.line);
    }
  }

  private void errorMessage(String error) {
    System.out.println("[ERROR] " + error);
  }

  private boolean validateSentence() {
    if (p.token == 201 || p.token == 202 || p.token == 203 || p.token == 204 || // Tipos de objetos
        p.token == 205 || p.token == 207 || p.token == 208 || p.token == 209 ||
        p.token == 212 || p.token == 213 || p.token == 217 || p.token == 219 ||
        p.token == 220) {
      return true;
    } else {
      return false;
    }
  }

  private void bloque() {
    if (validateSentence()) {
      switch (p.token) {
        case 201: // Tipos de dato
          p = p.next;
          declare();
          break;
        case 202: // Tipos de dato
          p = p.next;
          declare();
          break;
        case 204: // Tipos de dato
          p = p.next;
          declare();
          break;
        case 217: // Tipos de dato
          p = p.next;
          declare();
          break;
        case 219: // Tipos de dato
          p = p.next;
          declare();
          break;
        case 203: // Tipos de dato
          p = p.next;
          declare();
          break;
        case 205: // Begin
          System.out.println("Inicio de Bloque de enunciados Linea " + p.line);
          p = p.next;
          enunciateBlock();
          break;
        case 207:
          p = p.next;
          read();
          break;
        case 208:
          p = p.next;
          write();
          break;
        case 209:
          p = p.next;
          conditional();
          break;
        case 212:
          p = p.next;
          loop();
          break;
        case 213:
          p = p.next;
          loop();
          break;
        case 220:
          p = p.next;
          print();
          break;
      }
    }
  }

  private void declare() {
    // Aquí va la implementación de la función declare
    if (p != null && p.token == 100) {
      String tempVar = p.lexema;

      p = p.next;

      if (p != null && p.token == 123) {
        p = p.next;

        if (p != null && (p.token == 100 || p.token == 101 || p.token == 102 || p.token == 124)) {
          System.out.println("Variable " + tempVar + " declarada Linea " + p.line);
          p = p.next;

          if (p != null && p.token == 120) {
            p = p.next;
          } else {
            errorSintacticoEncontrado = true;
            errorMessage("Se esperaba un ';' Linea " + (p.line - 1));
          }
        } else {
          errorSintacticoEncontrado = true;
          errorMessage("Se esperaba un valor para la variable Linea " + p.line);
        }
      } else {
        errorMessage("Se esperaba un simbolo de '=' Linea" + p.line);
        errorSintacticoEncontrado = true;
      }
    } else {
      errorMessage("Se esperaba un identificador. ");
      errorSintacticoEncontrado = true;
    }
  }

  private void enunciateBlock() {
    while (p != null && !errorSintacticoEncontrado && p.token != 206 && p.token != 211) {
      switch (p.token) {
        case 101:
          p = p.next;
          operation();
          break;
        case 102:
          p = p.next;
          operation();
          break;
        case 201:
          p = p.next;
          declare();
          break;
        case 202:
          p = p.next;
          declare();
          break;
        case 203:
          p = p.next;
          declare();
          break;
        case 204:
          p = p.next;
          declare();
          break;
        case 217:
          p = p.next;
          declare();
          break;
        case 219:
          p = p.next;
          declare();
          break;
        case 209:
          p = p.next;
          conditional();
          break;
        case 212:
          p = p.next;
          loop();
          break;
        default:
          p = p.next;
          break;
      }

      if (p != null && p.token == 206) {
        System.out.println("Fin de Bloque de enunciados Linea " + p.line);
        int tempLine = p.line;
        p = p.next;
        p = p.next;

        if (p != null && p.token == 209 && p.line == tempLine) {
          System.out.println("Fin de if Linea " + p.line);
          p = p.next;
        }

        if (p != null && p.token == 213 && p.line == tempLine) {
          System.out.println("Fin de while do Linea " + p.line);
          p = p.next;
        }
      }

      if (p != null && p.token == 211) {
        System.out.println("else Linea " + p.line);
      }
    }
  }

  private void operation() {
    if (p != null && (p.token == 103 || p.token == 104 || p.token == 105 || p.token == 106)) {
      p = p.next;

      if (p != null && (p.token == 100 || p.token == 101 || p.token == 102)) {
        System.out.println("Operación realizada Linea " + p.line);
        p = p.next;

        if (p != null && p.token == 120) {
          p = p.next;
        } else {
          errorSintacticoEncontrado = true;
          errorMessage("Se esperaba un ';' Linea " + p.line);
        }
      } else {
        errorSintacticoEncontrado = true;
        errorMessage("Valor no apto para realizar operacion Linea " + p.line);
      }

    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Se esperaba un operador aritmetico Linea " + p.line);
    }
  }

  private void conditional() {
    if (p != null && p.token == 125) {
      p = p.next;
      condition();

      if (p != null && p.token == 126) {
        p = p.next;

        if (p != null && p.token == 210) {
          System.out.println("Bloque de enunciados if  Linea " + p.line);
          p = p.next;
          enunciateBlock();

          if (p != null && p.token == 211) {
            System.out.println("Bloque de enunciados  Linea" + p.line);
            p = p.next;
          }
        } else {
          errorSintacticoEncontrado = true;
          errorMessage("Se esperaba 'then' Linea " + p.line);
        }
      } else {
        errorSintacticoEncontrado = true;
        errorMessage("Se esperaba ')' Linea " + p.line);
      }
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Se esperaba un '(' Linea " + p.line);
    }
  }

  private void condition() {
    if (p != null && (p.token == 100 || p.token == 101 || p.token == 102)) {
      p = p.next;

      if (p != null && (p.token == 108 || p.token == 109 || p.token == 110 ||
          p.token == 111 || p.token == 112 || p.token == 113)) {
        p = p.next;

        if (p != null && (p.token == 100 || p.token == 101 || p.token == 102)) {
          System.out.println("Condicion. Linea " + p.line);
          p = p.next;

          if (p != null && p.token == 120) {
            p = p.next;
          } else {
            errorSintacticoEncontrado = true;
            errorMessage("Se esperaba un ';' Linea " + p.line);
          }
        } else {
          errorSintacticoEncontrado = true;
          errorMessage("Condicion Invalida Linea " + p.line);
        }
      } else {
        errorSintacticoEncontrado = true;
        errorMessage("Se esperaba un operador logico Linea " + p.line);
      }
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Dato no valido Linea " + p.line);
    }
  }

  private void loop() {
    if (p != null && p.token == 125) {
      p = p.next;
      condition();

      if (p != null && p.token == 126) {
        System.out.println("while  Linea " + p.line);
        p = p.next;

        enunciateBlock();

        if (p != null && p.token == 206) {
          p = p.next;

          if (p != null && p.token == 120) {
            p = p.next;
          } else {
            errorSintacticoEncontrado = true;
            errorMessage("Se esperaba un ';', Linea " + p.line);
          }
        }

      } else {
        errorSintacticoEncontrado = true;
        errorMessage("Se esperaba ' ) ' Linea " + p.line);
      }
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Se esperaba '( '  Linea " + p.line);
    }
  }

  private void print() {
    if (p != null && p.token == 124) {
      p = p.next;
      System.out.println("cadena Linea " + p.line);
    } else if (p != null && (p.token == 100 || p.token == 101 || p.token == 102)) {
      switch (p.token) {
        case 100:
          System.out.println("identificador. Linea " + p.line);
          p = p.next;
          break;
        case 101:
          System.out.println("numero entero. Linea " + p.line);
          p = p.next;
          break;
        case 102:
          System.out.println("numero decimal. Linea " + p.line);
          p = p.next;
          break;
      }
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Valor Invalido. Linea " + p.line);
    }
  }

  private void read() {
    if (p != null && p.token == 100) {
      System.out.println("identificador. Linea " + p.line);
      p = p.next;
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Se esperaba un dato. Linea " + p.line);
    }
  }

  private void write() {
    if (p != null && p.token == 124) {
      p = p.next;
      System.out.println("Cadena. Linea " + p.line);
    } else if (p != null && (p.token == 100 || p.token == 101 || p.token == 102)) {
      switch (p.token) {
        case 100:
          System.out.println("identificador. Linea " + p.line);
          p = p.next;
          break;
        case 101:
          System.out.println("entero. Linea " + p.line);
          p = p.next;
          break;
        case 102:
          System.out.println("decimal. Linea " + p.line);
          p = p.next;
          break;
      }
    } else {
      errorSintacticoEncontrado = true;
      errorMessage("Valor Invalido. Linea " + p.line);
    }
  }
}
