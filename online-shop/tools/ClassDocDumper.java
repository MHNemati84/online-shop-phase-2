import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * تولید جداول جزئیات کلاس‌ها برای گزارش LaTeX با استفاده از Reflection؛
 * تضمین می‌کند نام‌ها و امضاها دقیقاً با کد یکسان باشند.
 */
public class ClassDocDumper {

    public static void main(String[] args) throws Exception {
        Path classesDir = Path.of(args[0]);
        Path outputFile = Path.of(args[1]);
        List<Class<?>> classes = loadClasses(classesDir);
        classes.sort(Comparator.comparing(Class::getName));
        try (PrintWriter writer = new PrintWriter(Files.newOutputStream(outputFile), false, StandardCharsets.UTF_8)) {
            writeHeader(writer);
            writeSection(writer, "لایه Model", classes, "ir.ac.aut.shop.model", true);
            writeSection(writer, "لایه Service", classes, "ir.ac.aut.shop.service", true);
            writeSection(writer, "لایه CLI", classes, "ir.ac.aut.shop.cli", true);
            writeSection(writer, "لایه Main", classes, "ir.ac.aut.shop", false);
            writeFooter(writer);
        }
        System.out.println("Generated " + outputFile + " for " + classes.size() + " classes");
    }

    private static List<Class<?>> loadClasses(Path classesDir) throws IOException {
        List<Class<?>> classes = new ArrayList<>();
        try (var stream = Files.walk(classesDir)) {
            stream.filter(path -> path.toString().endsWith(".class"))
                    .filter(path -> !path.toString().contains("$"))
                    .forEach(path -> {
                        String relative = classesDir.relativize(path).toString()
                                .replace('\\', '/')
                                .replace(".class", "");
                        String className = relative.replace('/', '.');
                        if (!className.startsWith("ir.ac.aut.shop.")) {
                            return;
                        }
                        try {
                            classes.add(Class.forName(className));
                        } catch (ClassNotFoundException exception) {
                            throw new IllegalStateException("کلاس یافت نشد: " + className, exception);
                        }
                    });
        }
        return classes;
    }

    private static void writeSection(PrintWriter writer, String title,
                                     List<Class<?>> classes, String packagePrefix,
                                     boolean includeSubPackages) {
        List<Class<?>> sectionClasses = classes.stream()
                .filter(clazz -> packagePrefix.equals(clazz.getPackageName())
                        || (includeSubPackages
                                && clazz.getPackageName().startsWith(packagePrefix + ".")))
                .toList();
        if (sectionClasses.isEmpty()) {
            return;
        }
        writer.println("\\section{" + title + "}");
        writer.println();
        for (Class<?> clazz : sectionClasses) {
            writeClass(writer, clazz);
        }
    }

    private static void writeClass(PrintWriter writer, Class<?> clazz) {
        String simpleName = clazz.getSimpleName();
        String packageName = clazz.getPackageName();
        String kind = clazz.isInterface() ? "رابط"
                : clazz.isEnum() ? "enum"
                : clazz.isRecord() ? "record" : "کلاس";
        writer.println("\\subsection{" + latexEscape(simpleName) + "}");
        writer.println();
        writer.println("\\textbf{نوع:} " + kind
                + "\\quad \\textbf{بسته:} \\lr{" + latexEscape(packageName) + "}");
        writer.println();
        writer.println("\\begin{longtable}{|p{4.9cm}|p{9.8cm}|}");
        writer.println("\\caption{اجزای \\lr{" + latexEscape(simpleName) + "}}\\\\");
        writer.println("\\hline");
        writer.println("\\textbf{جزء} & \\textbf{نوع / امضا} \\\\ \\hline \\endfirsthead");
        writer.println("\\hline \\textbf{جزء} & \\textbf{نوع / امضا} \\\\ \\hline \\endhead");
        for (Field field : declaredFieldsSorted(clazz)) {
            String fieldKind = Modifier.isStatic(field.getModifiers()) ? "ثابت" : "فیلد";
            writer.println("\\lr{\\scriptsize " + latexEscape(field.getName()) + "} (" + fieldKind + ") & \\lr{"
                    + latexEscape(visibilityOf(field.getModifiers()) + " "
                            + simplifyTypeName(field.getGenericType().getTypeName()))
                    + "} \\\\ \\hline");
        }
        List<Constructor<?>> constructors = new ArrayList<>(List.of(clazz.getDeclaredConstructors()));
        constructors.sort(Comparator.comparing(ClassDocDumper::signatureOf));
        for (Constructor<?> constructor : constructors) {
            writer.println("سازنده & \\lr{\\small\\ttfamily " + latexEscape(signatureOf(constructor)) + "} \\\\ \\hline");
        }
        for (Method method : declaredMethodsSorted(clazz)) {
            if (method.isSynthetic()) {
                continue;
            }
            String methodKind = Modifier.isStatic(method.getModifiers()) ? "متد ایستا" : "متد";
            writer.println("\\lr{\\scriptsize " + latexEscape(method.getName()) + "} (" + methodKind + ") & \\lr{\\small\\ttfamily "
                    + latexEscape(signatureOf(method)) + "} \\\\ \\hline");
        }
        writer.println("\\end{longtable}");
        writer.println();
    }

    private static List<Field> declaredFieldsSorted(Class<?> clazz) {
        List<Field> fields = new ArrayList<>(List.of(clazz.getDeclaredFields()));
        fields.removeIf(Field::isSynthetic);
        fields.sort(Comparator.comparing(Field::getName));
        return fields;
    }

    private static List<Method> declaredMethodsSorted(Class<?> clazz) {
        List<Method> methods = new ArrayList<>(List.of(clazz.getDeclaredMethods()));
        methods.removeIf(Method::isSynthetic);
        methods.sort(Comparator.comparing(Method::getName)
                .thenComparing(ClassDocDumper::signatureOf));
        return methods;
    }

    private static String signatureOf(java.lang.reflect.Executable executable) {
        StringBuilder builder = new StringBuilder();
        builder.append(visibilityOf(executable.getModifiers())).append(" ");
        if (executable instanceof Method method) {
            builder.append(method.getName());
        } else {
            builder.append(executable.getDeclaringClass().getSimpleName());
        }
        builder.append("(");
        List<String> parameterTypes = new ArrayList<>();
        var parameters = executable.getParameters();
        int firstParameter = executable instanceof java.lang.reflect.Constructor<?>
                && executable.getDeclaringClass().isEnum() ? 2 : 0;
        for (int index = firstParameter; index < parameters.length; index++) {
            var parameter = parameters[index];
            parameterTypes.add(parameter.getName() + ": "
                    + simplifyTypeName(parameter.getParameterizedType().getTypeName()));
        }
        builder.append(String.join(", ", parameterTypes));
        builder.append(")");
        if (executable instanceof Method method) {
            builder.append(" : ").append(
                    simplifyTypeName(method.getGenericReturnType().getTypeName()));
        }
        return builder.toString();
    }

    private static String visibilityOf(int modifiers) {
        return switch (modifiers & (Modifier.PUBLIC | Modifier.PROTECTED | Modifier.PRIVATE)) {
            case Modifier.PUBLIC -> "public";
            case Modifier.PROTECTED -> "protected";
            case Modifier.PRIVATE -> "private";
            default -> "package-private";
        };
    }

    private static String simplifyTypeName(String typeName) {
        return typeName
                .replace("ir.ac.aut.shop.", "")
                .replace("java.lang.", "")
                .replace("java.util.", "")
                .replace("java.time.", "")
                .replace("java.math.", "");
    }

    private static String latexEscape(String text) {
        return text.replace("\\", "\\textbackslash{}")
                .replace("_", "\\_")
                .replace("&", "\\&")
                .replace("#", "\\#")
                .replace("$", "\\$");
    }

    private static void writeHeader(PrintWriter writer) {
        writer.println("% به صورت خودکار از روی کد کامپایل‌شده تولید شده است؛ ویرایش دستی ندارد.");
        writer.println();
    }

    private static void writeFooter(PrintWriter writer) {
        // هیچ محتوای پایانی لازم نیست
    }
}
