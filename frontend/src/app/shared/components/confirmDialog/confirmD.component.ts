import { Component, inject } from '@angular/core';
import { MAT_SNACK_BAR_DATA, MatSnackBarRef } from '@angular/material/snack-bar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
    selector: 'app-delete-confirm-snackbar',
    standalone: true,
    imports: [MatButtonModule, MatIconModule],
    templateUrl: './confirmD.component.html',
    styleUrl: './confirm.component.scss'
})

export class ConfirmActs {
    prData = inject<{ productName: string }>(MAT_SNACK_BAR_DATA);
    private snackRef = inject(MatSnackBarRef<ConfirmActs>);

    cancel(): void {
        this.snackRef.dismiss();
    }

    confirm(): void {
        this.snackRef.dismissWithAction();
    }
}