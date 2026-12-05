/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.update;

public enum UpdateState {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    OUTDATED,
    DOWNLOADING,
    VERIFYING,
    READY,
    FAILED
}
