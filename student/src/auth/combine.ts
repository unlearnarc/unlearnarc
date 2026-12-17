// import { IamBrowserClient } from '@combine/iam-browser';
//
// /**
//  * Sign in with a Combine account (the Combine IAM / Keycloak). The IAM token is only used once, to
//  * get UnlearnArc's own session from the backend, and is then dropped; it is never stored.
// const url = (import.meta.env.VITE_IAM_URL ?? '').replace(/\/$/, '');
// const config = {
//   url,
//   realm: import.meta.env.VITE_IAM_REALM || 'combine',
//   clientId: import.meta.env.VITE_IAM_CLIENT_ID || 'unlearnarc-web',
// };
//
// /** Remembers that this session came from the IAM, so signing out also ends the IAM session. */
// export const VIA_COMBINE_KEY = 'ua_via_combine';
// export const COMBINE_CALLBACK_PATH = '/auth/combine';
//
// export const combineEnabled = Boolean(url);
//
// const newClient = () => new IamBrowserClient({ keycloak: { url: config.url, realm: config.realm, clientId: config.clientId } });
//
// async function reachable(): Promise<boolean> {
//   try {
//     const res = await fetch(`${config.url}/realms/${config.realm}/.well-known/openid-configuration`, { signal: AbortSignal.timeout(3000) });
//     return res.ok;
//   } catch {
//     return false;
//   }
// }
//
// /** Sends the browser to the Combine sign-in page. */
// export async function startCombineLogin(register = false): Promise<void> {
//   if (!combineEnabled) throw new Error('Sign-in with Combine is not set up on this site.');
//   if (!(await reachable())) throw new Error('The Combine sign-in service is unreachable right now.');
//   const client = newClient();
//   await client.adapter.init({ pkceMethod: 'S256', checkLoginIframe: false });
//   const redirectUri = `${window.location.origin}${COMBINE_CALLBACK_PATH}`;
//   await (register ? client.register({ redirectUri }) : client.login({ redirectUri }));
// }
//
// /** Completes the redirect back from the IAM and returns the IAM access token. */
// export async function finishCombineLogin(): Promise<string> {
//   if (!combineEnabled) throw new Error('Sign-in with Combine is not set up on this site.');
//   const client = newClient();
//   const authenticated = await client.adapter.init({ pkceMethod: 'S256', checkLoginIframe: false });
//   const token = client.adapter.token;
//   if (!authenticated || !token) throw new Error('Sign-in with Combine was not completed.');
//   return token;
// }
//
// /** Ends the IAM session too, so the next visit asks for credentials again. Best effort. */
// export async function combineLogout(): Promise<void> {
//   if (!combineEnabled || !(await reachable())) return;
//   const client = newClient();
//   await client.adapter.init({ pkceMethod: 'S256', checkLoginIframe: false });
//   await client.logout({ redirectUri: `${window.location.origin}/login` });
// }
export {};
