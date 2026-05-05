package io.github.xiaomengzheng.emailorganizer.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import jakarta.annotation.security.PermitAll;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Layout
@PermitAll
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");

        H1 title = new H1("Email Organizer");
        title.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE,
                LumoUtility.Flex.GROW);

        HorizontalLayout header = new HorizontalLayout(toggle, title, buildUserWidget());
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM);

        addToNavbar(header);
    }

    private void addDrawerContent() {
        Span appName = new Span("Email Organizer");
        appName.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.LARGE);

        SideNav nav = new SideNav();
        SideNavItem dashboardItem = new SideNavItem("Dashboard", DashboardView.class);
        dashboardItem.setPrefixComponent(VaadinIcon.DASHBOARD.create());
        nav.addItem(dashboardItem);

        Scroller scroller = new Scroller(nav);
        scroller.addClassNames(LumoUtility.Padding.SMALL);

        addToDrawer(appName, scroller);
    }

    private HorizontalLayout buildUserWidget() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        String name = "User";
        String email = "";
        if (auth instanceof OAuth2AuthenticationToken token) {
            OAuth2User user = token.getPrincipal();
            name = user.getAttribute("name");
            if (name == null) name = "User";
            email = user.getAttribute("email");
            if (email == null) email = "";
        }

        Avatar avatar = new Avatar(name);
        avatar.addClassNames(LumoUtility.Margin.Start.SMALL);

        Span nameSpan = new Span(name);
        nameSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.FontWeight.SEMIBOLD);

        HorizontalLayout widget = new HorizontalLayout(nameSpan, avatar);
        widget.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        widget.setSpacing(true);
        return widget;
    }
}
