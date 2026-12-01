import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class Remap {

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        return bos.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        final Map<String, String> cls = new HashMap<String, String>();
        final Map<String, String> fld = new HashMap<String, String>();
        final Map<String, String> mth = new HashMap<String, String>();

        String inJar;
        String outJar;
        boolean stripParamAnnotations = false;
        int i = 0;
        if (args[0].equals("--strip")) {
            stripParamAnnotations = true;
            i = 1;
        }
        if (args.length - i > 2) {
            BufferedReader br = new BufferedReader(new FileReader(args[i]));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("CL: ")) {
                    String[] p = line.split("\\s+");
                    cls.put(p[1], p[2]);
                } else if (line.startsWith("FD: ")) {
                    String[] p = line.split("\\s+");
                    fld.put(p[1], p[2]);
                } else if (line.startsWith("MD: ")) {
                    String[] p = line.split("\\s+");
                    mth.put(p[1] + " " + p[2], p[3]);
                }
            }
            br.close();
            inJar = args[i + 1];
            outJar = args[i + 2];
        } else {
            inJar = args[i];
            outJar = args[i + 1];
        }

        Remapper remapper = new Remapper() {
            @Override
            public String map(String internalName) {
                String v = cls.get(internalName);
                return v == null ? internalName : v;
            }

            @Override
            public String mapMethodName(String owner, String name, String descriptor) {
                String v = mth.get(owner + "/" + name + " " + descriptor);
                if (v == null) return name;
                return v.substring(v.lastIndexOf('/') + 1);
            }

            @Override
            public String mapFieldName(String owner, String name, String descriptor) {
                String v = fld.get(owner + "/" + name);
                if (v == null) return name;
                return v.substring(v.lastIndexOf('/') + 1);
            }
        };

        new java.io.File(outJar).getParentFile().mkdirs();
        ZipFile in = new ZipFile(inJar);
        ZipOutputStream out = new ZipOutputStream(new FileOutputStream(outJar));
        java.util.Enumeration<? extends ZipEntry> en = in.entries();
        while (en.hasMoreElements()) {
            ZipEntry ze = en.nextElement();
            byte[] data = readAll(in.getInputStream(ze));
            if (ze.getName().endsWith(".class")) {
                ClassReader cr = new ClassReader(data);
                ClassWriter cw = new ClassWriter(0);
                ClassVisitor visitor = new ClassRemapper(cw, remapper);
                if (stripParamAnnotations) {
                    visitor = new ClassVisitor(Opcodes.ASM5, visitor) {
                        @Override
                        public MethodVisitor visitMethod(int access, String name, String desc, String sig, String[] ex) {
                            final MethodVisitor mv = super.visitMethod(access, name, desc, sig, ex);
                            return new MethodVisitor(Opcodes.ASM5, mv) {
                                @Override
                                public AnnotationVisitor visitParameterAnnotation(int parameter, String descriptor, boolean visible) {
                                    return null;
                                }
                            };
                        }
                    };
                }
                cr.accept(visitor, 0);
                data = cw.toByteArray();
            }
            ZipEntry ne = new ZipEntry(ze.getName());
            out.putNextEntry(ne);
            out.write(data);
            out.closeEntry();
        }
        out.close();
        in.close();
        System.out.println("written -> " + outJar);
    }
}
