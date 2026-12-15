import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OrgAddressComponent } from './org-address.component';

describe('OrgAddressComponent', () => {
  let component: OrgAddressComponent;
  let fixture: ComponentFixture<OrgAddressComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OrgAddressComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrgAddressComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
