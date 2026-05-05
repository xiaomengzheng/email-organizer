package io.github.xiaomengzheng.emailorganizer.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import com.vaadin.flow.theme.lumo.LumoUtility;
import io.github.xiaomengzheng.emailorganizer.entity.EmailCategory;
import io.github.xiaomengzheng.emailorganizer.entity.EmailRecord;
import io.github.xiaomengzheng.emailorganizer.service.GmailService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Email Dashboard")
@PermitAll
public class DashboardView extends VerticalLayout {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private final GmailService gmailService;

    private final Div primarySection = new Div();
    private final Div promotionsSection = new Div();
    private final Div socialSection = new Div();
    private final Span lastRefreshed = new Span();
    private final ProgressBar progressBar = new ProgressBar();

    private OAuth2AuthenticationToken auth;

    public DashboardView(GmailService gmailService) {
        this.gmailService = gmailService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().set("background", "var(--lumo-contrast-5pct)");

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken token) {
            this.auth = token;
        }

        add(buildTopBar(), buildContent());

        if (auth != null) {
            loadEmails();
        } else {
            showUnauthenticated();
        }
    }

    private HorizontalLayout buildTopBar() {
        H2 title = new H2("Daily Summary");
        title.addClassNames(LumoUtility.Margin.NONE, LumoUtility.FontSize.XLARGE);

        lastRefreshed.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);
        lastRefreshed.setText("Not refreshed yet");

        Button refresh = new Button("Refresh", e -> loadEmails());
        refresh.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        progressBar.setVisible(false);
        progressBar.setIndeterminate(true);
        progressBar.setWidth("120px");

        HorizontalLayout bar = new HorizontalLayout(title, lastRefreshed, progressBar, refresh);
        bar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        bar.setWidthFull();
        bar.addClassNames(LumoUtility.Padding.Horizontal.LARGE, LumoUtility.Padding.Vertical.MEDIUM,
                LumoUtility.Background.BASE, LumoUtility.BoxShadow.SMALL);
        bar.setFlexGrow(1, title);
        return bar;
    }

    private Div buildContent() {
        configureSection(primarySection, "Primary", "#1a73e8");
        configureSection(promotionsSection, "Promotions", "#e37400");
        configureSection(socialSection, "Social", "#0f9d58");

        Div grid = new Div(primarySection, promotionsSection, socialSection);
        grid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(3, 1fr)")
                .set("gap", "var(--lumo-space-l)")
                .set("padding", "var(--lumo-space-l)")
                .set("box-sizing", "border-box");
        grid.setWidthFull();
        return grid;
    }

    private void configureSection(Div section, String label, String accentColor) {
        section.getStyle()
                .set("background", "var(--lumo-base-color)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("box-shadow", "var(--lumo-box-shadow-xs)")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("min-height", "400px");
        section.getElement().setAttribute("data-label", label);
        section.getElement().setAttribute("data-accent", accentColor);
    }

    private void loadEmails() {
        progressBar.setVisible(true);
        lastRefreshed.setText("Refreshing...");

        UI ui = UI.getCurrent();
        Thread.ofVirtual().start(() -> {
            List<EmailRecord> emails = gmailService.fetchAndCategorize(auth, 50);
            ui.access(() -> {
                renderSection(primarySection, "Primary", "#1a73e8",
                        emails.stream().filter(e -> e.getCategory() == EmailCategory.PRIMARY).toList(),
                        false);
                renderSection(promotionsSection, "Promotions", "#e37400",
                        emails.stream().filter(e -> e.getCategory() == EmailCategory.PROMOTIONS).toList(),
                        true);
                renderSection(socialSection, "Social", "#0f9d58",
                        emails.stream().filter(e -> e.getCategory() == EmailCategory.SOCIAL).toList(),
                        false);
                progressBar.setVisible(false);
                lastRefreshed.setText("Updated " + LocalDateTime.now().format(TIME_FMT));
            });
        });
    }

    private void renderSection(Div section, String title, String accentColor,
                                List<EmailRecord> emails, boolean showDeleteAll) {
        section.removeAll();

        // Header
        H3 heading = new H3(title + " (" + emails.size() + ")");
        heading.getStyle()
                .set("margin", "0")
                .set("padding", "var(--lumo-space-m) var(--lumo-space-l)")
                .set("background", accentColor)
                .set("color", "white")
                .set("font-size", "var(--lumo-font-size-m)");

        Div header = new Div(heading);
        if (showDeleteAll && !emails.isEmpty()) {
            Button deleteAll = new Button("Delete All", e -> trashAll(emails, section, title, accentColor));
            deleteAll.addThemeVariants(ButtonVariant.LUMO_SMALL);
            deleteAll.getStyle()
                    .set("color", "white")
                    .set("border", "1px solid rgba(255,255,255,0.5)")
                    .set("background", "rgba(255,255,255,0.15)")
                    .set("margin-left", "auto");
            header.getStyle()
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("padding", "var(--lumo-space-s) var(--lumo-space-l)")
                    .set("background", accentColor);
            header.add(deleteAll);
        }

        // Cards
        Div cards = new Div();
        cards.getStyle()
                .set("overflow-y", "auto")
                .set("flex", "1")
                .set("padding", "var(--lumo-space-s)");

        if (emails.isEmpty()) {
            Span empty = new Span("No emails");
            empty.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
            empty.getStyle().set("padding", "var(--lumo-space-l)").set("display", "block");
            cards.add(empty);
        } else {
            AtomicInteger count = new AtomicInteger(emails.size());
            emails.forEach(email -> cards.add(buildEmailCard(email, showDeleteAll, () ->
                    heading.setText(title + " (" + count.decrementAndGet() + ")"))));
        }

        section.add(header, cards);
    }

    private Div buildEmailCard(EmailRecord email, boolean deletable, Runnable onDelete) {
        Div card = new Div();
        card.getStyle()
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("margin-bottom", "var(--lumo-space-s)")
                .set("transition", "box-shadow 0.15s")
                .set("cursor", "default");
        card.getElement().addEventListener("mouseenter",
                e -> card.getStyle().set("box-shadow", "var(--lumo-box-shadow-s)"));
        card.getElement().addEventListener("mouseleave",
                e -> card.getStyle().remove("box-shadow"));

        // Sender + time row
        Span sender = new Span(email.getSender().isEmpty() ? email.getSenderEmail() : email.getSender());
        sender.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.SMALL);

        Span time = new Span(email.getReceivedAt() != null ? email.getReceivedAt().format(TIME_FMT) : "");
        time.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        HorizontalLayout topRow = new HorizontalLayout(sender, time);
        topRow.setWidthFull();
        topRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        topRow.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        topRow.setSpacing(false);

        // Subject
        Paragraph subject = new Paragraph(email.getSubject());
        subject.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.Margin.NONE,
                LumoUtility.Margin.Top.XSMALL);
        subject.getStyle().set("overflow", "hidden")
                .set("text-overflow", "ellipsis")
                .set("white-space", "nowrap")
                .set("max-width", "100%");

        // Snippet
        Paragraph snippet = new Paragraph(email.getSnippet());
        snippet.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY,
                LumoUtility.Margin.NONE, LumoUtility.Margin.Top.XSMALL);
        snippet.getStyle()
                .set("overflow", "hidden")
                .set("display", "-webkit-box")
                .set("-webkit-line-clamp", "2")
                .set("-webkit-box-orient", "vertical");

        card.add(topRow, subject, snippet);

        if (deletable) {
            Button del = new Button("Delete");
            del.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            del.getStyle().set("margin-top", "var(--lumo-space-s)");
            del.addClickListener(e -> {
                gmailService.trashEmail(email.getGmailId(), auth);
                card.getElement().removeFromParent();
                onDelete.run();
                Notification.show("Deleted", 2000, Notification.Position.BOTTOM_END);
            });
            card.add(del);
        }

        return card;
    }

    private void trashAll(List<EmailRecord> emails, Div section, String title, String accentColor) {
        progressBar.setVisible(true);
        UI ui = UI.getCurrent();
        Thread.ofVirtual().start(() -> {
            gmailService.trashAll(emails, auth);
            ui.access(() -> {
                renderSection(section, title, accentColor, List.of(), true);
                progressBar.setVisible(false);
                Notification n = Notification.show(emails.size() + " emails deleted", 3000,
                        Notification.Position.BOTTOM_END);
                n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            });
        });
    }

    private void showUnauthenticated() {
        removeAll();
        Div center = new Div();
        center.getStyle().set("display", "flex").set("justify-content", "center")
                .set("align-items", "center").set("height", "60vh");
        Paragraph msg = new Paragraph("Please sign in with Google to access your email dashboard.");
        msg.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.TextColor.SECONDARY);
        center.add(msg);
        add(center);
    }
}
