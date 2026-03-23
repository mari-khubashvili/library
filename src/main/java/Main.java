import Servlets.BookServlet;
import Servlets.BorrowServlet;
import Servlets.MemberServlet;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class Main {
    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir("temp");
        tomcat.setPort(8080);

        String contextPath = "";
        String docbase  = new File(".").getAbsolutePath();

        Context context = tomcat.addContext(contextPath,docbase);
        Tomcat.addServlet(context,"bookServlet",new BookServlet());
        context.addServletMappingDecoded("/books/*","bookServlet");
        Tomcat.addServlet(context,"memberServlet",new MemberServlet());
        context.addServletMappingDecoded("/members/*","memberServlet");
        Tomcat.addServlet(context,"borrowServlet",new BorrowServlet());
        context.addServletMappingDecoded("/borrow/*","borrowServlet");

        tomcat.start();
        tomcat.getConnector();
        tomcat.getServer().await();


    }
}
