const url = window.location.href.split("/admin/ui")[0];

window.env = {
  contentServer: {
    url,
  },
  jwtServer: {
    url,
  },
  // Renaming a key in atotiServers (here, "starter") breaks the widgets and dashboards saved with it.
  // To rename it, also update the serverKey attribute of each saved widget and dashboard on the content server.
  atotiServers: {
    starter: {
      url,
    },
  },
};
