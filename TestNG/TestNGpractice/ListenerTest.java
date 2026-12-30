package seleniumtestngtests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;

@Listeners(MyListener.class)
public class ListenerTest {

    @Test
    public void test1() {
        System.out.println("Executing Test 1");
    }

    @Test
    public void test2() {
        Assert.assertEquals(10, 20);
    }
}