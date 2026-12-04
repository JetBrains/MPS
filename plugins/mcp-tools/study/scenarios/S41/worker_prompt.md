You are working in the current folder, which contains an empty JetBrains MPS project. MPS is
running with the MCP server enabled and this project open. Follow CLAUDE.md and the MPS skills.

Task: a small DSL for reverse-proxy sites whose text gen writes one nginx-style configuration file per site.

1. Language `mcp.study.gateway` without a generator: the files come straight from the language's
   text gen. Concepts: root `Site` (name; int `port`; children `hosts: HostName[1..n]`,
   `headers: Header[0..n]`, `routes: Route[1..n]`); `HostName` (string `value`); `Header` (string
   `field`, string `value`); `SecretHeader` extends `Header` and adds nothing (other tools redact its
   value; in the file it is an ordinary header); abstract `Route` (string `path`); `ProxyRoute`
   extends `Route` (children `targets: Target[1..n]`); `Target` (string `address`); `StaticRoute`
   extends `Route` (string `dir`, boolean `listing`). Editors are not needed.
2. Solution `mcp.study.gatewaydemo`, model `mcp.study.gatewaydemo.sites`, two sites:
   - `Shop`: port 443; hosts `shop.example.com`, `www.shop.example.com`; headers: a `Header` with
     field `Link` and value `</app.css>; rel="preload"`, then a `SecretHeader` with field `X-Api-Key`
     and value `k\ey"7` (six characters: k, backslash, e, y, double quote, 7); routes in this order:
     proxy `/api/` to `10.0.0.1:8080`, `10.0.0.2:8080`; static `/static/` from `/srv/www/shop` with
     listing; proxy `/v2/` to `10.0.0.1:8080`, `10.0.0.2:8080`; proxy `/admin/` to `10.0.0.9:9000`.
   - `Docs`: port 80; host `docs.example.com`; no headers; routes: static `/` from `/srv/www/docs`
     without listing; proxy `/search/` to `10.0.1.5:7700`.
3. Text gen:
   a. One file per site in the model's default output folder: the site's text gen computes the
      lower-cased site name in its `filename` function and returns `conf` from its `extension`
      function (`shop.conf`, `docs.conf`).
   b. The file: line 1 `# generated from <Name>, do not edit`; then the upstream blocks (item e);
      then one empty line; then the `server` block. Inside `server`, in this order: `listen <port>;`;
      `server_name` and the hosts separated by one space, written with one list append that uses a
      separator; one `add_header` line per header; one `location` block per route. Every level of
      indentation, including inside the upstream blocks, comes from the text gen's indentation
      (two spaces per level): no string in the text gen contains two spaces in a row, no line ends
      in spaces, and the file ends with one newline.
   c. A header is `add_header <field> "<value>";`. A `SecretHeader` prints exactly like a `Header`,
      and only one place in the text gen writes the `add_header` line. Inside quotes (header values
      and `root`), `\` becomes `\\` and `"` becomes `\"`; write that escaping once and call it from
      both places.
   d. A route is `location <path> {`, its body one level deeper, and `}`. A static route's body is
      `root "<dir>";`, then `autoindex on;` only when `listing` is set. A proxy route's body is
      `proxy_pass http://pool_<n>;`.
   e. Proxy routes whose targets are the same addresses in the same order share one pool. Pools are
      numbered 1, 2, … per file, in the order of their first route. Each pool is printed once, in
      pool order: `upstream pool_<n> {`, one `server <address>;` line per target one level deeper,
      and `}`. Only the proxy route's text gen decides and writes pools. It asks a context object of
      the file, declared in the language's base text gen component, for its target list's number
      and whether that list is new; keep no pool state anywhere else (no static fields). For a
      new list it writes the upstream block into a text layout area of the file that comes before
      the `server` block. The site's text gen does not look at
      routes' kinds or targets and does not print pools.
   For `Shop` the complete file is:

```
# generated from Shop, do not edit
upstream pool_1 {
  server 10.0.0.1:8080;
  server 10.0.0.2:8080;
}
upstream pool_2 {
  server 10.0.0.9:9000;
}

server {
  listen 443;
  server_name shop.example.com www.shop.example.com;
  add_header Link "</app.css>; rel=\"preload\"";
  add_header X-Api-Key "k\\ey\"7";
  location /api/ {
    proxy_pass http://pool_1;
  }
  location /static/ {
    root "/srv/www/shop";
    autoindex on;
  }
  location /v2/ {
    proxy_pass http://pool_1;
  }
  location /admin/ {
    proxy_pass http://pool_2;
  }
}
```

4. Make the language and the solution after your last model change.
5. Done when: both modules make without errors; MPS writes `shop.conf` and `docs.conf` into the
   solution's generated sources, and they follow the rules above byte for byte (`shop.conf` is
   exactly the file shown); and `mps_mcp_check_root_node_problems` reports no errors on the
   language's structure and textGen models and on `mcp.study.gatewaydemo.sites`.

Do not roll back changes. Do not edit .mps/.mpl files as text. Do not write the .conf files
yourself. Stop and explain if blocked.
