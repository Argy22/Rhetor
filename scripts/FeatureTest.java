package dev.tinyasr.app;
import java.io.File;
import java.nio.file.*;
public class FeatureTest {
    static int checks;
    static void same(Object expected, Object result) {
        if (!expected.equals(result)) throw new AssertionError(expected+" != "+result);
        checks++;
    }
    public static void main(String[] args) throws Exception {
        String digits="1-2, τεστ, τεστ", words="Ένα-δύο, τεστ, τεστ";
        same(digits,SpokenPunctuation.format(words,1,1,1));
        same(words,SpokenPunctuation.format(digits,1,1,2));
        same(words,SpokenPunctuation.format(words,1,1,0));
        same(digits,new SpokenPunctuation.Live("el",1,1).render("Ένα-δύο κόμμα","τεστ κόμμα τεστ"));
        same(words,new SpokenPunctuation.Live("el-GR",0,2).render(digits,null));
        same("25;",new SpokenPunctuation.Live("el",2,1).render("είκοσι","πέντε σύμβολο ερωτηματικό"));
        same("1-2, test, test",SpokenPunctuation.format("One-two, test, test",0,1,1));
        same("One-two, test, test",SpokenPunctuation.format("1-2, test, test",0,1,2));
        same("Έχω 8 και 9",SpokenNumbers.format("Έχω οχτώ και εννιά",2,1));
        same("123",SpokenNumbers.format("one hundred and twenty-three",0,1));
        String untouched="3,14 4.5 01 0005 1000 17:20 12/10/2026 Pixel8 https://a.com/1 two@site.com";
        same(untouched,SpokenNumbers.format(untouched,0,2));
        for (int lang=0;lang<2;lang++) for(int i=0;i<1000;i++) {
            String n=String.valueOf(i);
            String name=SpokenNumbers.format(n,lang,2);
            if(name.equals(n)) throw new AssertionError(n);
            same(n,SpokenNumbers.format(name,lang,1));
        }
        Path tmp=Files.createTempDirectory("rhetor-audio");
        Path dir=Files.createDirectory(tmp.resolve("recordings"));
        File a=Files.createFile(dir.resolve("first.wav")).toFile();
        File b=Files.createFile(dir.resolve("second.ogg")).toFile();
        File c=Files.createFile(dir.resolve("third.wav")).toFile();
        File other=Files.createFile(dir.resolve("data.txt")).toFile();
        File export=Files.createFile(tmp.resolve("export.wav")).toFile();
        same(0,RecordingDeletion.remove(dir.toFile(),new File[]{a}));
        same(true,!a.exists() && b.exists() && c.exists());
        same(2,RecordingDeletion.remove(dir.toFile(),new File[]{other,export}));
        same(0,RecordingDeletion.remove(dir.toFile(),new File[]{b,c}));
        same(true,!b.exists() && !c.exists() && other.exists() && export.exists());
        for(Path path:new Path[]{other.toPath(),export.toPath(),dir,tmp}) Files.delete(path);
        System.out.println("Feature checks passed: "+checks);
    }
}
