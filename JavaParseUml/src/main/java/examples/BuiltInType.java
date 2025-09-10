package examples;

public enum BuiltInType {
    BYTE("byte"),
    SHORT("short"),
    INT("int"),
    INT_ARRAY("int[]"),
    INT_ARRAY2D("int[][]"),
    LONG("long"),
    FLOAT("float"),
    DOUBLE("double"),
    BOOLEAN("boolean"),
    BOOLEAN_2("Boolean"),
    CHAR("char"),
    VOID("void"),
    STRING("String"),
    POINT("Point"),
    STRING_ARRAY("String[]"),
    ARRAY_LIST_INT("ArrayList<Integer>"),
	ARRAY_LIST_STRING("ArrayList<String>"),
	ARRAY_LIST_POINT("ArrayList<Point>");

    private final String typeName;

    BuiltInType(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeName() {
        return typeName;
    }

    public static boolean contains(String type) {
        for (BuiltInType t : values()) {
            if (t.getTypeName().equals(type)) {
                return true;
            }
        }
        return false;
    }
}
