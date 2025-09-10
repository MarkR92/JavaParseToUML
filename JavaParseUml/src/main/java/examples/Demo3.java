package examples;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import services.FileServices;


public class Demo3 {
	
	static List<String> allDependencies = new ArrayList<>();
	static List<String> allAssociations= new ArrayList<>();
	static List<String> allCompositions= new ArrayList<>();
	static List<String> allAggregations= new ArrayList<>();
    static List<String> allInheritedDependencies = new ArrayList<>();
    private static Map<ClassOrInterfaceDeclaration, Set<String>> map = new HashMap<>();
    
    public static void main(String[] args) throws IOException {
        // Folder containing your Java source files
    	
    	// File projectSrc = new File("C:\\Users\\MarkR\\Downloads\\lab3_builder_pattern");
    	 //File projectSrc = new File("C:\\Users\\MarkR\\git\\DesignPat\\BuilderPattern");
//      File projectSrc = new File("C:\\Users\\MarkR\\git\\DesignPat\\FactoryMethod");
      // 
    	//File projectSrc = new File("C:\\Users\\MarkR\\git\\ElecBuild\\ElecBuild\\src\\model");
    	File projectSrc = new File("C:\\Users\\MarkR\\git\\DesignPat\\AggregationExample");
    
        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver());
        typeSolver.add(new JavaParserTypeSolver(projectSrc));

        List<File> javaFiles = new ArrayList<>();
        FileServices.collectJavaFiles(projectSrc, javaFiles);


        for (File file : javaFiles) {
          
            CompilationUnit cu = StaticJavaParser.parse(file);
            List<ClassOrInterfaceDeclaration> classList=cu.findAll(ClassOrInterfaceDeclaration.class);
            for (ClassOrInterfaceDeclaration cls : classList) {
            	
                printClassInfo(cls,classList);
            }

            // Enums
            for (EnumDeclaration en : cu.findAll(EnumDeclaration.class)) {
                System.out.println("{");
                System.out.println("  name: \"" + en.getNameAsString() + "\",");
                System.out.println("  type: \"enum\"");
                System.out.println("}");
            }
        }
        
        for (String dep : allDependencies) {
            String type = dep.split("..>")[1].trim();
            if (!BuiltInType.contains(type)) {
                System.out.println(dep);
            }
        }
        for (String dep : allAssociations) {
            String type = dep.split("-->")[1].trim();
            if (!BuiltInType.contains(type)) {
                System.out.println(dep);
            }
        }
        for (String dep : allCompositions) {
            String type = dep.split("\\*--")[1].trim();
            if (!BuiltInType.contains(type)) {
                System.out.println(dep);
            }
        }
        for (String dep : allAggregations) {
            String type = dep.split("\\O--")[1].trim();
            if (!BuiltInType.contains(type)) {
                System.out.println(dep);
            }
        }

    }
   
    
    private static void printClassInfo(ClassOrInterfaceDeclaration cls, List<ClassOrInterfaceDeclaration> classList) {
        
        String kind = cls.isInterface() ? "interface" : "class";
        String virtual = cls.isAbstract() ? "abstract " : "";
        Set<String> inheritedDependencies = new HashSet<>();

        // Build declaration line
        StringBuilder decl = new StringBuilder();
        decl.append(virtual).append(kind).append(" ").append(cls.getNameAsString());

        // extends
        if (!cls.getExtendedTypes().isEmpty()) {
            ClassOrInterfaceType parent = cls.getExtendedTypes(0);
            inheritedDependencies.addAll(findAllInheritedDependencies(Optional.of(cls), new HashSet<>()));
            decl.append(" extends ").append(parent.getNameAsString());
        }

        // implements
        if (!cls.getImplementedTypes().isEmpty() && !cls.isInterface()) {
            List<String> impls = new ArrayList<>();
            for (ClassOrInterfaceType impl : cls.getImplementedTypes()) {
                impls.add(impl.getNameAsString());
            }
            decl.append(" implements ").append(String.join(", ", impls));
        }

        System.out.println(decl.toString() + " {");

        // --- associations, aggregations, compositions ---
        Set<String> associations = new HashSet<>();
        Set<String> aggregations = new HashSet<>();
        Set<String> compositions = new HashSet<>();

        // Fields
        cls.getFields().forEach(field -> {
            String type = field.getElementType().asString();
            String modifier = "";
            switch (field.getAccessSpecifier()) {
                case PUBLIC :modifier = "+";break;
                case PRIVATE: modifier = "-";break;
                case PROTECTED : modifier = "#";break;
                default : modifier = "~";
            }
            //String name =field.get
            System.out.println(" "+modifier+type+" "+field.getVariables().get(0).getNameAsString());
        

            if (type.endsWith("[]") || type.startsWith("List") || type.startsWith("Set") || type.startsWith("Collection")) {
                aggregations.add( type);
            } else if (field.getVariables().get(0).getInitializer().isPresent()) {
                compositions.add( type );
            } else {
            	associations.add( type);
            }
        });

        // Methods
//        cls.getMethods().forEach(method -> {
//            method.getParameters().forEach(param -> {
//            	associations.add(param.getType().asString() );
//            });
//            if (!method.getType().isVoidType()) {
//            	associations.add(method.getType().asString() ); // return type
//            }
//        });

        // Print collected associations
//        if (!associations.isEmpty()) {
//            System.out.println("  associations: [" + String.join(", ", allAssociations) + "],");
//        }
//        if (!aggregations.isEmpty()) {
//            System.out.println("  aggregations: [" + String.join(", ", aggregations) + "],");
//        }
//        if (!compositions.isEmpty()) {
//            System.out.println("  compositions: [" + String.join(", ", compositions) + "]");
//        }

        // --- methods ---
        List<String> methods = new ArrayList<>();
        Set<String> dependencies = new HashSet<>();

        List<String> inheritedTypes = new ArrayList<>();
        cls.getExtendedTypes().forEach(ext -> inheritedTypes.add(ext.getNameAsString()));
        cls.getImplementedTypes().forEach(impl -> inheritedTypes.add(impl.getNameAsString()));

        for (MethodDeclaration method : cls.getMethods()) {
            method.getParameters().forEach(p -> {
                String type = p.getType().asString();
                if (!inheritedDependencies.contains(type)) {
                    dependencies.add(type);
                }
            });
            if (!method.getType().isVoidType()) {
                String type = method.getType().asString();
                if (!inheritedDependencies.contains(type)) {
                    dependencies.add(type);
                }
            }
            method.getThrownExceptions().forEach(ex -> {
                String type = ex.asString();
                if (!inheritedDependencies.contains(type)) {
                    dependencies.add(type);
                }
            });
            method.findAll(com.github.javaparser.ast.expr.VariableDeclarationExpr.class).forEach(varDecl -> {
                String localType = varDecl.getElementType().asString();
                if (!inheritedDependencies.contains(localType)) {
                    dependencies.add(localType);
                }
            });
            // Build UML method signature
            String params = method.getParameters().stream()
                    .map(p -> p.getType().asString() + " " + p.getNameAsString())
                    .collect(Collectors.joining(", "));
            String modifier = "";
            switch (method.getAccessSpecifier()) {
                case PUBLIC :modifier = "+";break;
                case PRIVATE: modifier = "-";break;
                case PROTECTED : modifier = "#";break;
                default : modifier = "~";
            }
            String returnType = method.getType().isVoidType() ? "" : ": " + method.getType().asString();
            String signature = method.isAbstract() && !kind.equals("interface") 
                    ? "{abstract} " + modifier + method.getNameAsString() + "(" + params + ")" + returnType
                    : modifier + method.getNameAsString() + "(" + params + ")" + returnType;

            methods.add(signature);
        }

        if (!methods.isEmpty()) {
            System.out.println(" " + String.join("\n ", methods));
        }

        // Add dependencies for final dependency printing
        for (String dep : dependencies) {
            allDependencies.add(cls.getNameAsString() + " ..> " + dep);
        }
        for (String association : associations) {
            allAssociations.add(cls.getNameAsString() + " --> " + association);
        }
        for (String comp : compositions) {
            allCompositions.add(cls.getNameAsString() + " *-- " + comp);
        }
        for (String agg : aggregations) {
        	allAggregations.add(cls.getNameAsString() + " o-- " + agg);
        }
        


        System.out.println("}");
    }

    private static Set<String> findAllInheritedDependencies(Optional<Node> nodeOpt, Set<String> deps) {
    	
        if (!nodeOpt.isPresent()) {
            return deps;
        }
        Node node = nodeOpt.get();

        if (node instanceof ClassOrInterfaceDeclaration) {
            ClassOrInterfaceDeclaration cls = (ClassOrInterfaceDeclaration) node;
         
            for (MethodDeclaration method : cls.getMethods()) {
                // --- dependencies from parameters ---
                method.getParameters().forEach(p -> {
                    String type = p.getType().asString();
                    deps.add(type);
                      
                });
                // --- dependency from return type ---
                if (!method.getType().isVoidType()) {
                    String type = method.getType().asString();
                   
                    deps.add(type);
                    
                }

                // --- dependencies from thrown exceptions ---
                method.getThrownExceptions().forEach(ex -> {
                    String type = ex.asString();
                  
                    deps.add(type);
                    
                });
            }
           
        }

        return findAllInheritedDependencies(node.getParentNode(), deps);
    }

}
