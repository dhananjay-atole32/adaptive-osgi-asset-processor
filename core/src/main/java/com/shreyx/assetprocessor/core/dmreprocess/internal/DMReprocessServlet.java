package com.shreyx.assetprocessor.core.dmreprocess.internal;

import com.shreyx.assetprocessor.core.dmreprocess.api.DynamicMediaReprocessService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.*;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.paths=/bin/shreyx/dm-reprocess",
        "sling.servlet.methods=POST",
        "sling.servlet.extensions=json"
    }
)
public class DMReprocessServlet extends SlingAllMethodsServlet {

    @Reference private DynamicMediaReprocessService service;

    @Override
    protected void doPost(SlingHttpServletRequest req, SlingHttpServletResponse resp)
            throws ServletException, IOException {
        int override = -1;
        try { override = Integer.parseInt(req.getParameter("batchSize")); } catch (Exception ignore) {}
        int submitted = service.runOnce(override);
        resp.setContentType("application/json");
        resp.getWriter().write("{\"submitted\":" + submitted + "}");
    }
}
