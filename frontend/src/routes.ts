import { type RouteConfig, layout, route } from "@react-router/dev/routes";

export default [
    layout("routes/home.tsx", [
        route("/", "routes/index/index.tsx"),
    ]),
    route("/tour/:id", "routes/tour-detail/tour-detail.tsx"),
    route("/point-of-interest/:id", "routes/point-of-interest-detail/point-of-interest-detail.tsx"),
    layout("layouts/profile-layout.tsx", [
        route("/profile", "routes/my-profile/my-profile.tsx"),
        route("/profile/friends", "routes/my-profile/my-friends.tsx"),
        route("/profile/tours", "routes/my-profile/my-tours.tsx"),
        route("/profile/groups", "routes/my-profile/my-groups.tsx"),
        route("/profile/notifications", "routes/my-profile/my-notifications.tsx"),
        route("/profile/payments", "routes/my-profile/my-payments.tsx"),
        route("/profile/edit", "routes/my-profile/edit-profile.tsx"),
        route("/profile/edit/password", "routes/my-profile/edit-password.tsx"),
        route("/profile/delete", "routes/my-profile/delete-profile.tsx")
    ]),
    layout("layouts/admin-layout.tsx", [
        route("/admin/users", "routes/admin/user-management/user-management.tsx"),
        route("/admin/users/:id", "routes/admin/user-management/user-profile.tsx"),
        route("/admin/poi", "routes/admin/poi-management/poi-management.tsx"),
        route("/admin/poi/edit/:id", "routes/admin/edit-poi/edit-poi.tsx"),
        route("/admin/billing", "routes/admin/billing.tsx"),
        route("/admin/profile", "routes/admin/admin-profile.tsx"),
        route("/admin/profile/edit", "routes/my-profile/edit-profile.tsx", { id: "admin-edit-profile" }),
        route("/admin/profile/edit/password", "routes/my-profile/edit-password.tsx", { id: "admin-edit-password" }),
        route("/admin/profile/delete", "routes/my-profile/delete-profile.tsx", { id: "admin-delete-profile" }),
        route("/admin/notifications", "routes/admin/admin-notifications.tsx"),
        route("/admin/create", "routes/admin/create-admin-account/create-admin-account.tsx"),
        route("/admin/addpoi", "routes/admin/create-poi/create-poi.tsx"),
        route("/admin/tours", "routes/admin/tour-management/tour-management.tsx")
    ]),
    layout("layouts/protected-layout.tsx", [
        route("/tour-builder", "routes/route-builder/route-builder.tsx"),
        route("/admin/tours/edit/:id", "routes/admin/edit-tour/edit-tour.tsx"),
    ]),
    layout("layouts/anoymous-layout-nav.tsx", [
        route("/signup", "routes/signup/signup.tsx"),
    ]),
    layout("layouts/anonymous-layout.tsx", [
        route("/login", "routes/login/login.tsx")
    ]),
    route("/unauthorized", "routes/error-routes/unauthorized.tsx"),
    route("*", "routes/error-routes/not-found.tsx", { id: "catch-all" })
] satisfies RouteConfig;
