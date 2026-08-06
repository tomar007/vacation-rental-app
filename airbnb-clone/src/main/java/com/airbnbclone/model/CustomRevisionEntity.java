package com.airbnbclone.model;

import com.airbnbclone.AppConfig.CustomRevisionListener;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.RevisionEntity;

/**
 * Replaces Envers' default REVINFO table with our own, so we can add
 * extra columns beyond just revision number + timestamp.
 *
 * DefaultRevisionEntity already gives us:
 *   - id (the revision number, auto-managed by Envers)
 *   - timestamp (auto-populated by Envers)
 * We're extending it to add one more column: who made the change.
 *
 * @RevisionEntity tells Envers "use THIS class as the rev-info table
 * instead of the built-in one." The value points to the listener
 * (below) that actually populates our custom field.
 */
@Entity
@Table(name = "revision_info")
@Getter
@Setter
@RevisionEntity(CustomRevisionListener.class)
@NoArgsConstructor
public class CustomRevisionEntity extends DefaultRevisionEntity {
    // Placeholder for now since there's no auth yet - the listener
    // below sets this to a stub value. Once real auth exists, update
    // the listener to pull the actual logged-in user instead.
    private Long changedByUser;
}
