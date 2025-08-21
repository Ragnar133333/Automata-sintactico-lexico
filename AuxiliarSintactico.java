public class AuxiliarSintactico {
    boolean errorSintacticoEncontrado = false;
    Token p = null;

    public void sintaxAnalisis() {
        if (p != null && p.token == 200) { // Palabra reservada: program
            p = p.next;

            if (p != null && p.token == 100) { // Identificador
                p = p.next;

                if (p != null && p.token == 125) { // Inicia lista identificador '('
                    p = p.next;

                    idList();

                    if (p != null && p.token == 126) { // Final lista identificador ')'
                        p = p.next;

                        if (p != null && p.token == 120) { // Punto y coma
                            p = p.next;

                            block();

                            if (p != null && p.token == 206) { // End
                                enunciateBlock();
                                if (p != null && p.token == 118) { // Punto
                                    System.out.println("\nFinal. Linea " + p.line);
                                } else {
                                    errorSintacticoEncontrado = true;
                                    errorMessage("'.'");
                                }
                            } else {
                                errorSintacticoEncontrado = true;
                                errorMessage("end");
                            }

                        } else {
                            errorSintacticoEncontrado = true;
                            errorMessage("';'");
                        }

                    } else {
                        errorSintacticoEncontrado = true;
                        errorMessage("')'");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("'('");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("Identificador");
            }
        } else {
            errorSintacticoEncontrado = true;
            errorMessage("'program'");
        }
    }

    public void idList() {
        if (p != null && p.token == 100) { // Identificador
            p = p.next;

            if (p != null && p.token == 119) { // Coma
                p = p.next;
                enunciateBlock();
                idList();
            } else if (p != null && p.token == 126) {
                // No hacer nada, es el fin de la lista de identificadores
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("',' o ')'");
            }

        } else {
            errorSintacticoEncontrado = true;
            errorMessage("Identificador");
        }
    }

    private void block() {
        while (p != null && !errorSintacticoEncontrado && p.token != 206) {
            if (p != null && p.token == 221) { // var
                p = p.next;
                def();
                
            }else if (p.token == 205) { // begin
                p = p.next;
                enunciateBlock();
                if (p != null && p.token == 206) { // end
                    p = p.next;
                    
                    if (p != null && p.token == 118) {
                        p = p.next;
                        if (p != null) {
                            errorSintacticoEncontrado = true;
                            errorMessage("No se permite nada después del 'end'.");
                        }
                    }else{
                        errorSintacticoEncontrado = true;
                        errorMessage("'.'");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("end");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("declaracion o begin");
            }
        }
    }

    private void def() {
        if (p != null && p.token == 100) { // Identificador
            p = p.next;

            if (p != null && p.token == 119) { // Coma
                p = p.next;
                def();
            } else if (p != null && p.token == 127) { // Dos puntos
                p = p.next;

                if (p != null && (p.token == 201 || p.token == 202)) { // Tipo de dato
                    p = p.next;

                    if (p != null && p.token == 120) { // Punto y coma
                        p = p.next;
                    } else {
                        errorSintacticoEncontrado = true;
                        errorMessage("';'");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("Tipo de dato");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("',' o ':'");
            }
        } else {
            p = p.next;
        }
    }

    private void enunciateBlock() {
        while (p != null && p.token != 206) {
            switch (p.token) {
                case 100: // Identificador
                    p = p.next;
                    operAsign();
                    break;
                case 105:
                case 118:
                case 119:
                case 121:
                    p = p.next;
                break;
                case 205: //begin
                case 206:
                 block();
                 if (p != null) {
                    errorSintacticoEncontrado = true;
                    errorMessage("No se permite nada después del 'end'.");
                }
                break;
                case 209: // if
                    p = p.next;
                    alternative();
                    break;
                case 212: // while
                    p = p.next;
                    loop();
                    break;
                case 207: // read
                case 208: // write
                case 220: // print
                    io();
                case 221: //var
                 def();
                break;
                default:
                    errorSintacticoEncontrado = true;
                    errorMessage("Declaracion o enunciado");
                    return;
            }
        }
    }

    private void operAsign() {
        if (p != null && p.token == 123 || (p.token == 100 || p.token == 101)) { // '='
            p = p.next;

            if (p != null && (p.token == 100 || p.token == 101)) { // Identificador o digito
                p = p.next;

                if (p != null && p.token == 120) { // ';'
                    p = p.next;
                } else if (p != null && (p.token >= 103 && p.token <= 107)) { // Operadores aritméticos
                    p = p.next;

                    if (p != null && (p.token == 100 || p.token == 101)) { // Identificador o digito
                        p = p.next;

                        if (p != null && p.token == 120) { // ';'
                            p = p.next;
                        } else {
                            errorSintacticoEncontrado = true;
                            errorMessage("';'");
                        }
                    } else {
                        errorSintacticoEncontrado = true;
                        errorMessage("Identificador o digito");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("Operador aritmetico o ';'");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("Identificador o digito");
            }
        } else {
            errorSintacticoEncontrado = true;
            errorMessage("Operador relacional '='");
        }
    }

    private void alternative() {
        if (p != null && p.token == 125) { // '('
            p = p.next;
            condition();

            if (p != null && p.token == 126) { // ')'
                p = p.next;

                if (p != null && p.token == 210) { // then
                    p = p.next;

                    if (p != null && p.token == 205) { // begin
                        p = p.next;
                        enunciateBlock();

                        if (p != null && p.token == 206) { // end
                            p = p.next;
                        } else if (p != null && p.token == 211) { // else
                            p = p.next;
                            enunciateBlock();

                            if (p != null && p.token == 206) { // end
                                p = p.next;
                            } else {
                                errorSintacticoEncontrado = true;
                                errorMessage("end");
                            }
                        } else {
                            errorSintacticoEncontrado = true;
                            errorMessage("end o else");
                        }
                    } else {
                        errorSintacticoEncontrado = true;
                        errorMessage("begin");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("then");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("')'");
            }
        } else {
            errorSintacticoEncontrado = true;
            errorMessage("'('");
        }
    }

    private void condition() {
        if (p != null && (p.token == 100 || p.token == 101)) { // Identificador o digito
            p = p.next;

            if (p != null && (p.token >= 108 && p.token <= 113)) { // Operadores relacionales
                p = p.next;

                if (p != null && (p.token == 100 || p.token == 101)) { // Identificador o digito
                    p = p.next;
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("Identificador o digito");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("operador relacional");
            }
        } else {
            errorSintacticoEncontrado = true;
            errorMessage("Identificador o digito");
        }
    }

    private void loop() {
        if (p != null && p.token == 125) { // '('
            p = p.next;
            condition();

            if (p != null && p.token == 126) { // ')'
                p = p.next;

                if (p != null && p.token == 213) { // do
                    p = p.next;
                    enunciateBlock();

                    if (p != null && p.token == 206) { // end
                        p = p.next;
                    } else {
                        errorSintacticoEncontrado = true;
                        errorMessage("end");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("do");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("')'");
            }
        } else {
            errorSintacticoEncontrado = true;
            errorMessage("'('");
        }
    }

    private void io() {
        if (p.token == 220) { // print
            p = p.next;

            if (p != null && p.token == 105) { // '*'
                p = p.next;

                if (p != null && p.token == 119) { // ','
                    p = p.next;

                    if (p != null && p.token == 121) { // '''
                        p = p.next;

                        while (p != null && p.token != 121) { // '''
                            p = p.next;
                        }

                        if (p != null && p.token == 121) { // '''
                            p = p.next;
                            if (p != null && p.token == 120) {
                                p = p.next;
                            } else {
                                errorSintacticoEncontrado = true;
                                errorMessage("';'");
                            }
                        } else {
                            errorSintacticoEncontrado = true;
                            errorMessage("'");
                        }
                    } else {
                        errorSintacticoEncontrado = true;
                        errorMessage("'");
                    }
                } else {
                    errorSintacticoEncontrado = true;
                    errorMessage("','");
                }
            } else {
                errorSintacticoEncontrado = true;
                errorMessage("'*'");
            }
        }
    }

    private void errorMessage(String expected) {
        if(p != null){
            System.out.println("Error de sintaxis en la linea " + p.line + ". Se esperaba: " + expected + " y se encontro " + p.token);
        }else{
            System.out.println("" );
        }
                
    }
}
