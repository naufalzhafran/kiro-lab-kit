/** 125000 -> "Rp125.000,00" */
export function rupiah(amount: number): string {
  return 'Rp' + amount.toLocaleString('id-ID', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

/** "8808147613743643" -> "8808 1476 1374 3643" */
export function groupVa(vaNumber: string): string {
  return vaNumber.replace(/(\d{4})(?=\d)/g, '$1 ');
}
