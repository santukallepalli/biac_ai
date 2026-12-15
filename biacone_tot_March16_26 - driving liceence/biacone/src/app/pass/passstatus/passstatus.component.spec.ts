import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassstatusComponent } from './passstatus.component';

describe('PassstatusComponent', () => {
  let component: PassstatusComponent;
  let fixture: ComponentFixture<PassstatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassstatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassstatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
