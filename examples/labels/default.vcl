# Multi-tenant routing with VCL labels, loaded with:
#   vinyl-cli vcl.label tenant_a a.vcl
#   vinyl-cli vcl.label tenant_b b.vcl
vcl 4.1;

backend default { .host = "127.0.0.1"; .port = "8080"; }

sub vcl_recv {
    // Route by host; don't touch "admin requests here.
    if (req.http.host == "a.example.com") { return (vcl(tenant_a)); }
    if (req.http.host == "b.example.com") { return (vcl(tenant_b)); }
}

sub vcl_hash {
    if (!req.http.host) { return (fail("missing Host header")); }
    hash_data(req.http.host);
    hash_data(req.url);
    return (lookup);
}

sub vcl_purge {
    if (req.http.X-Purge-Token != "secret") { return (fail("purge not allowed")); }
    return (synth(200, "Purged"));
}

sub vcl_synth {
    set resp.http.Content-Type = "text/html; charset=utf-8";
    synthetic({"<!doctype html>
<p class="status">"} + resp.reason + {"</p>"});
    return (deliver);
}
