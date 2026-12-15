// Taxa de servico cobrada de quem nao e assinante premium.
// Ninguem fica premium sozinho (evita burlar a taxa): o campo `premium`
// so muda por acao de admin, no backend.
export const SERVICE_FEE_RATE = 0.2;

// Preco avulso pra imprimir o PDF de um cartao, pra quem nao tem plano.
export const PDF_CARD_PRICE = 0.5;

export interface OrderTotals {
  subtotal: number;
  fee: number;
  printCount: number;
  printFee: number;
  total: number;
  isPremium: boolean;
}

export function isPremiumUser(user: any): boolean {
  return !!(user && user.id && user.premium);
}

// A taxa de servico incide so sobre as apostas, nao sobre a impressao.
export function calculateOrder(subtotal: number, user: any, printCount = 0): OrderTotals {
  const premium = isPremiumUser(user);
  const fee = premium ? 0 : subtotal * SERVICE_FEE_RATE;
  const printFee = premium ? 0 : printCount * PDF_CARD_PRICE;
  return {
    subtotal,
    fee,
    printCount,
    printFee,
    total: subtotal + fee + printFee,
    isPremium: premium,
  };
}
