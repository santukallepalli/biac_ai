import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorTypemasterComponent } from './vendor-typemaster.component';

describe('VendorTypemasterComponent', () => {
  let component: VendorTypemasterComponent;
  let fixture: ComponentFixture<VendorTypemasterComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorTypemasterComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorTypemasterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
