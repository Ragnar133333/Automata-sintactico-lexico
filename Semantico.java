import java.util.HashMap;
import java.util.Map;

public class Semantico {
    // Tabla de símbolos para almacenar variables declaradas
    private Map<String, Symbol> symbolTable;
    private boolean errorSemanticoEncontrado = false;
    private Token currentToken = null;

    // Constructor
    public Semantico() {
        this.symbolTable = new HashMap<>();
    }

    // Clase interna para representar símbolos en la tabla
    private static class Symbol {
        String name; // Nombre de la variable
        String type; // Tipo de dato (character, integer, real, boolean)
        Object value; // Valor de la variable
        int line; // Línea donde fue declarada
        boolean initialized; // Si ha sido inicializada

        public Symbol(String name, String type, int line) {
            this.name = name;
            this.type = type;
            this.line = line;
            this.initialized = false;
            this.value = null;
        }
    }

    // Método principal de análisis semántico que sigue el flujo del diagrama
    public void analisisSemantico(Token tokenHead) {
        if (tokenHead == null) {
            errorMessage("No hay tokens para analizar");
            return;
        }

        currentToken = tokenHead;

        // Verificar estructura del programa según el diagrama
        if (!verificarEstructuraPrograma()) {
            return;
        }

        // Analizar declaraciones y uso de variables
        analizarDeclaracionesYUso();

        // Mostrar tabla de símbolos final
        mostrarTablaSimbolos();

        // Mostrar resultado del análisis
        if (!errorSemanticoEncontrado) {
            System.out.println("\n[SEMÁNTICO] Análisis semántico completado exitosamente.");
        } else {
            System.out.println("\n[SEMÁNTICO] Análisis semántico completado con errores.");
        }
    }

    // Verificar estructura básica del programa
    private boolean verificarEstructuraPrograma() {
        // Verificar palabra clave 'program'
        if (currentToken == null || currentToken.token != 200) {
            errorMessage("Se esperaba la palabra 'program' al inicio", currentToken);
            return false;
        }

        currentToken = currentToken.next;

        // Verificar nombre del programa
        if (currentToken == null || currentToken.token != 100) {
            errorMessage("Se esperaba el nombre del programa", currentToken);
            return false;
        }

        String programName = currentToken.lexema;
        System.out.println("[SEMÁNTICO] Programa: " + programName);

        return true;
    }

    // Analizar declaraciones y uso de variables según el diagrama
    private void analizarDeclaracionesYUso() {
        while (currentToken != null && !errorSemanticoEncontrado) {
            switch (currentToken.token) {
                case 201: // character
                case 202: // integer
                case 203: // real
                case 204: // boolean
                case 217: // implicit
                case 219: // dimension
                    procesarDeclaracion();
                    break;

                case 100: // identificador (posible asignación)
                    procesarUsoVariable();
                    break;

                case 207: // read
                    procesarLectura();
                    break;

                case 208: // write
                case 220: // print
                    procesarEscritura();
                    break;

                case 209: // if
                    procesarCondicional();
                    break;

                case 212: // while
                case 213: // do
                    procesarBucle();
                    break;

                default:
                    currentToken = currentToken.next;
                    break;
            }
        }
    }

    // Procesar declaración de variable según el diagrama
    private void procesarDeclaracion() {
        String tipoVariable = obtenerTipoToken(currentToken.token);
        currentToken = currentToken.next;

        // Verificar que sigue un identificador
        if (currentToken == null || currentToken.token != 100) {
            errorMessage("Se esperaba un identificador después del tipo", currentToken);
            return;
        }

        String nombreVariable = currentToken.lexema;
        int lineaDeclaracion = currentToken.line;

        // Verificar si la variable ya fue declarada
        if (symbolTable.containsKey(nombreVariable)) {
            errorMessage("Variable '" + nombreVariable + "' ya fue declarada en línea "
                    + symbolTable.get(nombreVariable).line, currentToken);
            return;
        }

        // Agregar variable a la tabla de símbolos
        Symbol nuevoSimbolo = new Symbol(nombreVariable, tipoVariable, lineaDeclaracion);
        symbolTable.put(nombreVariable, nuevoSimbolo);

        currentToken = currentToken.next;

        // Verificar asignación inicial (=)
        if (currentToken != null && currentToken.token == 123) { // símbolo =
            currentToken = currentToken.next;

            // Verificar valor asignado
            if (currentToken != null && esValorValido(currentToken)) {
                if (verificarCompatibilidadTipos(tipoVariable, currentToken)) {
                    nuevoSimbolo.initialized = true;
                    nuevoSimbolo.value = obtenerValor(currentToken);
                    System.out.println("[SEMÁNTICO] Variable '" + nombreVariable +
                            "' de tipo '" + tipoVariable + "' declarada e inicializada en línea " + lineaDeclaracion);
                } else {
                    errorMessage("Tipo incompatible en asignación de variable '" + nombreVariable + "'", currentToken);
                }
                currentToken = currentToken.next;
            } else {
                errorMessage("Valor inválido en inicialización de variable '" + nombreVariable + "'", currentToken);
            }
        } else {
            System.out.println("[SEMÁNTICO] Variable '" + nombreVariable +
                    "' de tipo '" + tipoVariable + "' declarada sin inicializar en línea " + lineaDeclaracion);
        }
    }

    // Procesar uso de variable (asignaciones, operaciones)
    private void procesarUsoVariable() {
        String nombreVariable = currentToken.lexema;
        int lineaUso = currentToken.line;

        // Verificar si la variable está declarada
        if (!symbolTable.containsKey(nombreVariable)) {
            errorMessage("Variable '" + nombreVariable + "' no ha sido declarada", currentToken);
            currentToken = currentToken.next;
            return;
        }

        Symbol simbolo = symbolTable.get(nombreVariable);
        currentToken = currentToken.next;

        // Verificar si es una asignación
        if (currentToken != null && currentToken.token == 123) { // símbolo =
            currentToken = currentToken.next;

            if (currentToken != null && esValorValido(currentToken)) {
                if (verificarCompatibilidadTipos(simbolo.type, currentToken)) {
                    simbolo.value = obtenerValor(currentToken);
                    simbolo.initialized = true;
                    System.out.println(
                            "[SEMÁNTICO] Asignación válida a variable '" + nombreVariable + "' en línea " + lineaUso);
                } else {
                    errorMessage("Tipo incompatible en asignación a variable '" + nombreVariable + "'", currentToken);
                }
                currentToken = currentToken.next;
            }
        } else {
            // Verificar que la variable esté inicializada para su uso
            if (!simbolo.initialized) {
                errorMessage("Variable '" + nombreVariable + "' usada sin inicializar en línea " + lineaUso,
                        currentToken);
            } else {
                System.out.println("[SEMÁNTICO] Uso válido de variable '" + nombreVariable + "' en línea " + lineaUso);
            }
        }
    }

    // Procesar instrucción de lectura
    private void procesarLectura() {
        currentToken = currentToken.next; // saltar 'read'

        if (currentToken != null && currentToken.token == 100) { // identificador
            String nombreVariable = currentToken.lexema;

            if (!symbolTable.containsKey(nombreVariable)) {
                errorMessage("Variable '" + nombreVariable + "' no ha sido declarada para lectura", currentToken);
            } else {
                Symbol simbolo = symbolTable.get(nombreVariable);
                simbolo.initialized = true; // read inicializa la variable
                System.out.println("[SEMÁNTICO] Lectura válida de variable '" + nombreVariable + "'");
            }
            currentToken = currentToken.next;
        }
    }

    // Procesar instrucción de escritura
    private void procesarEscritura() {
        currentToken = currentToken.next; // saltar 'write' o 'print'

        if (currentToken != null) {
            if (currentToken.token == 100) { // identificador
                String nombreVariable = currentToken.lexema;

                if (!symbolTable.containsKey(nombreVariable)) {
                    errorMessage("Variable '" + nombreVariable + "' no ha sido declarada para escritura", currentToken);
                } else {
                    Symbol simbolo = symbolTable.get(nombreVariable);
                    if (!simbolo.initialized) {
                        errorMessage("Variable '" + nombreVariable + "' usada en escritura sin inicializar",
                                currentToken);
                    } else {
                        System.out.println("[SEMÁNTICO] Escritura válida de variable '" + nombreVariable + "'");
                    }
                }
            } else if (currentToken.token == 124) { // cadena literal
                System.out.println("[SEMÁNTICO] Escritura de cadena literal válida");
            }
            currentToken = currentToken.next;
        }
    }

    // Procesar estructura condicional
    private void procesarCondicional() {
        currentToken = currentToken.next; // saltar 'if'

        // Procesar condición entre paréntesis
        if (currentToken != null && currentToken.token == 125) { // (
            currentToken = currentToken.next;
            procesarCondicion();

            if (currentToken != null && currentToken.token == 126) { // )
                currentToken = currentToken.next;
                System.out.println("[SEMÁNTICO] Estructura condicional válida");
            }
        }
    }

    // Procesar estructura de bucle
    private void procesarBucle() {
        currentToken = currentToken.next; // saltar 'while' o 'do'

        // Procesar condición entre paréntesis
        if (currentToken != null && currentToken.token == 125) { // (
            currentToken = currentToken.next;
            procesarCondicion();

            if (currentToken != null && currentToken.token == 126) { // )
                currentToken = currentToken.next;
                System.out.println("[SEMÁNTICO] Estructura de bucle válida");
            }
        }
    }

    // Procesar condición en estructuras de control
    private void procesarCondicion() {
        if (currentToken != null && currentToken.token == 100) { // identificador
            String nombreVariable = currentToken.lexema;

            if (!symbolTable.containsKey(nombreVariable)) {
                errorMessage("Variable '" + nombreVariable + "' no declarada en condición", currentToken);
            } else {
                Symbol simbolo = symbolTable.get(nombreVariable);
                if (!simbolo.initialized) {
                    errorMessage("Variable '" + nombreVariable + "' usada en condición sin inicializar", currentToken);
                }
            }
            currentToken = currentToken.next;

            // Saltar operador lógico si existe
            if (currentToken != null && esOperadorLogico(currentToken.token)) {
                currentToken = currentToken.next;

                // Procesar segundo operando
                if (currentToken != null && esValorValido(currentToken)) {
                    currentToken = currentToken.next;
                }
            }
        }
    }

    // Métodos auxiliares
    private String obtenerTipoToken(int token) {
        switch (token) {
            case 201:
                return "character";
            case 202:
                return "integer";
            case 203:
                return "real";
            case 204:
                return "boolean";
            case 217:
                return "implicit";
            case 219:
                return "dimension";
            default:
                return "unknown";
        }
    }

    private boolean esValorValido(Token token) {
        return token.token == 100 || token.token == 101 || token.token == 102 || token.token == 124;
    }

    private boolean esOperadorLogico(int token) {
        return token >= 108 && token <= 113; // operadores lógicos
    }

    private boolean verificarCompatibilidadTipos(String tipoVariable, Token valorToken) {
        switch (tipoVariable) {
            case "integer":
                return valorToken.token == 101; // número entero
            case "real":
                return valorToken.token == 102 || valorToken.token == 101; // decimal o entero
            case "character":
                return valorToken.token == 124; // cadena
            case "boolean":
                return valorToken.token == 101 &&
                        (valorToken.lexema.equals("0") || valorToken.lexema.equals("1"));
            case "implicit":
            case "dimension":
                return true; // acepta cualquier tipo
            default:
                return false;
        }
    }

    private Object obtenerValor(Token token) {
        switch (token.token) {
            case 101:
                return Integer.parseInt(token.lexema);
            case 102:
                return Double.parseDouble(token.lexema);
            case 124:
                return token.lexema;
            default:
                return token.lexema;
        }
    }

    private void errorMessage(String mensaje) {
        System.out.println("[ERROR SEMÁNTICO] " + mensaje);
        errorSemanticoEncontrado = true;
    }

    private void errorMessage(String mensaje, Token token) {
        if (token != null) {
            System.out.println("[ERROR SEMÁNTICO] " + mensaje + " en línea " + token.line);
        } else {
            System.out.println("[ERROR SEMÁNTICO] " + mensaje);
        }
        errorSemanticoEncontrado = true;
    }

    // Mostrar tabla de símbolos
    private void mostrarTablaSimbolos() {
        System.out.println("\n=== TABLA DE SÍMBOLOS ===");
        System.out.println("Nombre\t\tTipo\t\tValor\t\tLínea\tInicializada");
        System.out.println("----------------------------------------------------------");

        for (Symbol simbolo : symbolTable.values()) {
            System.out.printf("%-15s %-15s %-15s %-8d %s%n",
                    simbolo.name,
                    simbolo.type,
                    simbolo.value != null ? simbolo.value.toString() : "null",
                    simbolo.line,
                    simbolo.initialized ? "Sí" : "No");
        }
        System.out.println("----------------------------------------------------------");
    }

    // Método para obtener el estado del análisis
    public boolean hayErroresSemanticos() {
        return errorSemanticoEncontrado;
    }

    // Método para obtener la tabla de símbolos (útil para otros análisis)
    public Map<String, Symbol> getTablaSimbolos() {
        Map<String, Symbol> tablaPublica = new HashMap<>();
        for (Map.Entry<String, Symbol> entry : symbolTable.entrySet()) {
            tablaPublica.put(entry.getKey(), entry.getValue());
        }
        return tablaPublica;
    }
}