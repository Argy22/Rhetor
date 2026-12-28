package dev.tinyasr.app;
class SpokenPunctuationTest {
    static int n=0;
    static void t(int lang,int mode,String s,String expected){
        String got=SpokenPunctuation.format(s,lang,mode);
        if(!expected.equals(got))throw new AssertionError(s+" -> ["+got+"] expected ["+expected+"]");
        n++;
    }
    static void live(String tag, int mode, String committed, String partial, String expected) {
        String actual = new SpokenPunctuation.Live(tag, mode).render(committed, partial);
        if (!expected.equals(actual)) throw new AssertionError(actual + " != " + expected);
        n++;
    }
    public static void main(String[] args){
        live("el",0,"Μια τελεία",null,"Μια τελεία");
        live("el-GR",1,"Γεια κόμμα", "τι κάνεις ερωτηματικό", "Γεια, τι κάνεις;");
        live("el",1,"Γεια κόμμα τι κάνεις ερωτηματικό",null,"Γεια, τι κάνεις;");
        live("el",2,"Βάλε μια τελεία σύμβολο","τελεία","Βάλε μια τελεία.");
        live("el",2,"Βάλε μια τελεία σύμβολο τελεία",null,"Βάλε μια τελεία.");
        live("el",1,"Πρώτη νέα","παράγραφος δεύτερη","Πρώτη\n\nΔεύτερη");
        live("en-US",1,"How are you question","mark","How are you?");
        live("auto",1,"","Καλημέρα θαυμαστικό","Καλημέρα!");
        live("uk",1,"period",null,"period");
        live("el",1,"Γεια","", "Γεια");
        t(1,1,"Καλημέρα κόμμα τι κάνεις ερωτηματικό νέα παράγραφος σήμερα θα πάω για τρέξιμο τελεία","Καλημέρα, τι κάνεις;\n\nΣήμερα θα πάω για τρέξιμο.");
        t(1,1,"Καλημέρα, κόμμα, πώς είσαι; Ερωτηματικό.","Καλημέρα, πώς είσαι;");
        t(1,1,"τέλεια νέα","τέλεια νέα");
        t(1,1,"Τι κάνεις?","Τι κάνεις;");
        t(1,1,"Εντάξει τελεία πάμε θαυμαστικό τώρα","Εντάξει. Πάμε! Τώρα");
        t(1,1,"Α άνω τελεία β άνω κάτω τελεία γ","Α· β: γ");
        t(1,1,"Δες άνω κάτω τελείες νέα γραμμή πρώτο","Δες:\nΠρώτο");
        t(1,1,"Πάμε αποσιωπητικά μετά παύλα τέλος","Πάμε… μετά — τέλος");
        t(1,1,"Κείμενο άνοιγμα παρένθεσης εδώ κλείσιμο παρένθεσης τελεία","Κείμενο (εδώ).");
        t(1,1,"Είπε άνοιγμα εισαγωγικών γεια κλείσιμο εισαγωγικών τελεία","Είπε «γεια».");
        t(1,1,"νέα γραμμή","\n");
        t(1,1,"Νέα παράγραφος.","\n\n");
        t(1,1,"ερωτηματικό",";");
        t(1,1,"Α ΚΟΜΜΑ Β ΤΕΛΕΙΑ","Α, Β.");
        t(1,2,"Η τελεία είναι σημείο στίξης σύμβολο τελεία","Η τελεία είναι σημείο στίξης.");
        t(1,2,"Το κόμμα σύμβολο κόμμα μετά","Το κόμμα, μετά");
        t(1,2,"σύμβολο νέα γραμμή","\n");
        t(1,0,"Γεια κόμμα σκέτο","Γεια κόμμα σκέτο");
        t(1,1,"κομμάτι τελεία","κομμάτι.");
        t(1,1,"https://example.org/?q=κόμμα","https://example.org/?q=κόμμα");
        t(0,1,"Hello comma how are you question mark new paragraph fine period","Hello, how are you?\n\nFine.");
        t(0,1,"Yes exclamation point next full stop hi","Yes! Next. Hi");
        t(0,1,"A semicolon b colon c","A; b: c");
        t(0,1,"He said open quote hello close quote period","He said “hello”.");
        t(0,1,"A open parenthesis b close parenthesis dash c ellipsis","A (b) — c…");
        t(0,2,"a period symbol period next line","a period. Next line");
        t(0,2,"symbol question mark","?");
        t(0,1,"commas periodical comma@example.com https://example.com/period","commas periodical comma@example.com https://example.com/period");
        t(0,1,"κόμμα τελεία","κόμμα τελεία");
        t(2,1,"Πότε ερωτηματικό","Πότε;");
        t(2,1,"When question mark","When?");
        t(1,1,"Α τελεία τελεία","Α.");
        t(1,1,"Ένα. Νέα παράγραφος. δύο","Ένα.\n\nΔύο");
        System.out.println("Passed: "+n);
    }
}
