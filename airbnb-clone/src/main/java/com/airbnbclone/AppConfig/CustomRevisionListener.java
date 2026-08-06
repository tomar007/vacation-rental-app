package com.airbnbclone.AppConfig;

import com.airbnbclone.model.CustomRevisionEntity;
import com.airbnbclone.model.User;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Envers calls newRevision() automatically, once, every time it's about
 * to add a new row into our custom revision_info table (i.e. every
 * time ANY @Audited entity gets inserted/updated/deleted, across your
 * whole app - not per-entity).
 *
 * The `revisionEntity` parameter arrives as a plain Object because
 * Envers doesn't know at compile time which revision entity class
 * you're using - we cast it to ours to set our custom field.
 */
public class CustomRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        CustomRevisionEntity customRevisionEntity = (CustomRevisionEntity) revisionEntity;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User user) {
            customRevisionEntity.setChangedByUser(user.getId());
        }
        // else: leave it null/unset - no authenticated user in context
        // (e.g. a scheduled job or system-initiated change)
    }
}
