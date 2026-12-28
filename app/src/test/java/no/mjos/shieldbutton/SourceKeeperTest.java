package no.mjos.shieldbutton;

import static org.junit.Assert.*;
import org.junit.Test;

public class SourceKeeperTest {
    @Test public void readsTheLog() {
        assertEquals(true, SourceKeeper.active("12-29 00:37:57.904 W/HdmiCecLocalDevicePlayback( 3699): HDMI-CEC: setIsActiveSource true"));
        assertEquals(false, SourceKeeper.active("W HdmiCecLocalDevicePlayback: HDMI-CEC: setIsActiveSource false"));
        assertNull(SourceKeeper.active("W HdmiCecLocalDevicePlayback: HDMI-CEC: mActiveSourceLost is not enabled!"));
    }
    private static String run(Boolean... seen) {
        SourceKeeper.Judge j = new SourceKeeper.Judge();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < seen.length; i++) out.append(j.act(6000 + i * 1500L, seen[i]) ? 'X' : '.');
        return out.toString();
    }
    @Test public void actsOnlyWhenItIsLost() {
        assertEquals("....", run(true, true, null, true));
        assertEquals("In passing", "......", run(true, false, false, true, false, true));
        assertEquals("...X....", run(true, false, false, false, true, true, true, true));
    }
    @Test public void givesUpAfterTwo() {
        Boolean[] never = new Boolean[36];
        java.util.Arrays.fill(never, false);
        String all = run(never);
        assertEquals(2, all.length() - all.replace("X", "").length());
        assertTrue("A pause between: " + all, all.lastIndexOf('X') - all.indexOf('X') >= 7);
    }
}
