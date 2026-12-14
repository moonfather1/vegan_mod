package moonfather.vegan_mod.integration;

import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.TheOneProbePlugin;

public class TopRegistration implements TheOneProbePlugin
{
    @Override
    public void register(ITheOneProbe probe)
    {
        probe.registerProvider(new TopInfoProvider());
    }
}
