import { Component, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { InputNumber } from 'primeng/inputnumber';
import { categoryName } from '../../categories';
import { InvalidDirective } from '../../invalid.directive';
import { ToastService } from '../../services/toast.service';
import {
  Category,
  RecordResponseItem,
  TallyoApiService,
  Transaction,
} from '../../tallyo-api.service';

const SPENDING_CATEGORIES: Category[] = [
  'GENERAL',
  'FIXED_COSTS',
  'COMFORT',
  'PLEASURES',
  'GOALS',
  'FINANCIAL_FREEDOM',
  'KNOWLEDGE',
];

@Component({
  selector: 'app-record-form',
  imports: [ReactiveFormsModule, InputNumber, InvalidDirective],
  templateUrl: './record-form.component.html',
})
export class RecordFormComponent {
  private readonly api = inject(TallyoApiService);
  private readonly toast = inject(ToastService);

  record = input<RecordResponseItem | null>(null);
  saved = output<void>();
  cancelled = output<void>();

  readonly categories = SPENDING_CATEGORIES.map((value) => ({
    value,
    name: categoryName(value),
  }));
  saving = signal(false);
  form = inject(FormBuilder).nonNullable.group({
    description: ['', [Validators.required, Validators.pattern(/\S/)]],
    amount: [null as number | null, [Validators.required, Validators.min(0)]],
    transactionDate: [today(), Validators.required],
    transaction: ['OUT' as Transaction],
    category: ['GENERAL' as Category],
  });

  ngOnInit() {
    const record = this.record();
    if (!record) {
      return;
    }
    this.form.setValue({
      description: record.description,
      amount: record.amount,
      transactionDate: record.transactionDate,
      transaction: record.transaction,
      category: record.category === 'NONE' ? 'GENERAL' : record.category,
    });
  }

  wrong(name: 'description' | 'amount' | 'transactionDate') {
    const control = this.form.controls[name];
    return control.touched && control.invalid;
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { amount, description, category, ...rest } = this.form.getRawValue();
    const data = {
      ...rest,
      amount: amount!,
      description: description.trim(),
      category: rest.transaction === 'IN' ? null : category,
    };
    const record = this.record();
    this.saving.set(true);
    (record
      ? this.api.updateRecord(record.id, data)
      : this.api.createRecord(data)
    ).subscribe({
      next: () => {
        this.toast.success(
          record ? 'Lançamento salvo' : 'Lançamento adicionado',
        );
        this.saved.emit();
      },
      error: () => {
        this.saving.set(false);
        this.toast.error(
          'O lançamento não foi salvo',
          'Verifique sua conexão e tente de novo.',
        );
      },
    });
  }
}

function today() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${now.getFullYear()}-${month}-${day}`;
}
