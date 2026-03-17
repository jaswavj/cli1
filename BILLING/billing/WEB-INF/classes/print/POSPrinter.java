import javax.print.*;
import javax.print.attribute.*;
import javax.print.attribute.standard.*;
import java.io.*;

public class POSPrinter {
    public static void main(String[] args) {
        try {
            // Find default printer
            PrintService service = PrintServiceLookup.lookupDefaultPrintService();

            // Sample ESC/POS commands
            // \u001B is ESC in unicode
            String data = "\u001B@" +                 // Initialize printer
                          "   SwiftBilling\n" +
                          " Nagercoil, Ph: 9597451419\n" +
                          "-----------------------------\n" +
                          "Item        Qty  Rate  Total\n" +
                          "Product A    2   50    100\n" +
                          "Product B    1   80     80\n" + 
                          "-----------------------------\n" +
                          "TOTAL:              180\n" +
                          "Paid (Cash):       200\n" +
                          "Change:             20\n" +
                          "-----------------------------\n" +
                          " Thank you! Visit again ??\n\n\n\n" +
                          "\u001DV1"; // Cut paper

            // Convert to bytes
            byte[] bytes = data.getBytes("UTF-8");

            // Create print job
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            Doc doc = new SimpleDoc(bytes, flavor, null);
            DocPrintJob job = service.createPrintJob();

            // Print
            job.print(doc, null);

            System.out.println("Bill Printed Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
