import java.util.concurrent.*;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class ScheduledTaskListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        // Run ReminderEmailTask every 24 hours, first run immediately (0 delay)
//       scheduler.scheduleAtFixedRate(new ReminderEmailTask(), 0, 1, TimeUnit.DAYS);
 scheduler.scheduleAtFixedRate(new ReminderEmailTask(), 0, 1, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        scheduler.shutdownNow();
    }
}
