package onl.tesseract.tesseractVelocity;

import com.google.inject.Inject;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import onl.tesseract.tesseractVelocity.commands.AltsCommands;
import onl.tesseract.tesseractVelocity.commands.BanCommands;
import onl.tesseract.tesseractVelocity.commands.GlobalChatCommands;
import onl.tesseract.tesseractVelocity.commands.KickCommands;
import onl.tesseract.tesseractVelocity.commands.ListCommands;
import onl.tesseract.tesseractVelocity.commands.MessageCommands;
import onl.tesseract.tesseractVelocity.commands.MuteCommands;
import onl.tesseract.tesseractVelocity.commands.ReloadCommands;
import onl.tesseract.tesseractVelocity.commands.StaffChatCommands;
import onl.tesseract.tesseractVelocity.command.LookupCommandHandler;
import onl.tesseract.tesseractVelocity.config.Config;
import onl.tesseract.tesseractVelocity.controller.command.chat.ServerCommands;
import onl.tesseract.tesseractVelocity.controller.listener.admin.BanListener;
import onl.tesseract.tesseractVelocity.controller.listener.admin.ChatListener;
import onl.tesseract.tesseractVelocity.controller.listener.admin.PlayerListener;
import onl.tesseract.tesseractVelocity.controller.listener.globalchat.GlobalChatChatListener;
import onl.tesseract.tesseractVelocity.controller.listener.staffchat.StaffChatChatListener;
import onl.tesseract.tesseractVelocity.controller.listener.vote.VoteListener;
import onl.tesseract.tesseractVelocity.repository.admin.AdminRepository;
import onl.tesseract.tesseractVelocity.repository.vote.VoteRepository;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;
import onl.tesseract.tesseractVelocity.service.vote.VoteService;
import org.slf4j.Logger;

import java.nio.file.Path;

@Plugin(
        id = "tesseractvelocity", name = "TesseractVelocity", version = "1.0-SNAPSHOT")
public final class TesseractVelocity {
    private static TesseractVelocity instance;

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;

    @Inject
    public TesseractVelocity(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
        instance = this;
    }

    public static TesseractVelocity getInstance() {
        if (instance == null) throw new IllegalStateException("instance has not been initialized");
        return instance;
    }

    public ProxyServer getServer() {
        return server;
    }

    public Logger getLogger() {
        return logger;
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        logger.info("Tesseract initialization");
        Config.load();
        Hibernate.init(Config.getDbAdmin());
        AdminService adminService = new AdminService(new AdminRepository(), server);
        VoteService voteService = new VoteService(new VoteRepository());
        new BanCommands(server, adminService).registerAll();
        new MuteCommands(server, adminService).registerAll();
        new KickCommands(server, adminService).registerAll();
        new ListCommands(server, adminService).registerAll();
        new AltsCommands(server, adminService).registerAll();
        new ReloadCommands(server).registerAll();
        new StaffChatCommands(server).registerAll();
        new GlobalChatCommands(server).registerAll();
        new MessageCommands(server, adminService).registerAll();
        new ServerCommands(server, this).registerAll();
        server.getEventManager().register(this, new BanListener(adminService));
        server.getEventManager().register(this, new PlayerListener(adminService));
        server.getEventManager().register(this, new VoteListener(voteService));
        server.getEventManager().register(this, new ChatListener(adminService));
        server.getEventManager().register(this, new StaffChatChatListener(server));
        server.getEventManager().register(this, new GlobalChatChatListener(server));
        // Enregistrement de la commande lookup
        BrigadierCommand lookupCommand = new LookupCommandHandler(adminService).createBrigadierCommand();
        server.getCommandManager().register(lookupCommand);
        logger.info("Commande lookup enregistrée avec permission tesseract.admin.lookup");
    }
}
